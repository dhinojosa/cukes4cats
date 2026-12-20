/*
 * Copyright (c) 2026 Evolutionnext
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to
 * use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of
 * the Software, and to permit persons to whom the Software is furnished to do so,
 * subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS
 * FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR
 * COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER
 * IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN
 * CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package com.evolutionnext.parser.examples

import cats.syntax.all.*
import com.evolutionnext.gherkin.{Cell, Example, Row, Table}
import com.evolutionnext.parser.ParserDiagnose
import munit.Clue.generate
import munit.ScalaCheckSuite
import org.scalacheck.Gen
import org.scalacheck.Prop.{forAll, forAllNoShrink}

class ExamplesParserSuite extends ScalaCheckSuite {
  test("test an example with the table flushed to the left") {
    val text = """Examples: Domestic
                 || weight | region   | cost |
                 || 1      | US       | 5.00 |
                 || 5      | US       | 8.50 |""".stripMargin
    val result = ExamplesParser.examplesChoiceWithTable.parseAll(text)
    val expected = Example(
      Option("Domestic"),
      Some(
        Table(
          Row(Cell("weight"), Cell("region"), Cell("cost")),
          Row(Cell("1"), Cell("US"), Cell("5.00")),
          Row(Cell("5"), Cell("US"), Cell("8.50"))
        ))
    )
    result match {
      case Right(example) => assertEquals(example, expected)
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("test an example with the table flushed to the left with an extra margin") {
    val text =
      """Examples: Domestic
        |  | weight | region   | cost |
        |  | 1      | US       | 5.00 |
        |  | 5      | US       | 8.50 |""".stripMargin
    val result = ExamplesParser.examplesChoiceWithTable.parseAll(text)
    val expected = Example(
      Option("Domestic"),
      Some(
        Table(
          Row(Cell("weight"), Cell("region"), Cell("cost")),
          Row(Cell("1"), Cell("US"), Cell("5.00")),
          Row(Cell("5"), Cell("US"), Cell("8.50"))
        ))
    )
    result match {
      case Right(example) => assertEquals(example, expected)
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  property("indentation does not affect an Examples block") {
    val indentation =
      Gen.choose(0, 8).flatMap(size => Gen.listOfN(size, Gen.oneOf(' ', '\t')).map(_.mkString))

    forAll(indentation) { margin =>
      val input =
        List(
          s"${margin}Examples: Domestic",
          s"${margin}| weight | region | cost |",
          s"${margin}| 1      | US     | 5.00 |"
        ).mkString("\n")

      val expected =
        Example(
          Some("Domestic"),
          Some(
            Table(
              Row(Cell("weight"), Cell("region"), Cell("cost")),
              Row(Cell("1"), Cell("US"), Cell("5.00"))
            ))
        )

      assertEquals(
        ExamplesParser.examplesChoiceWithTable.parseAll(input),
        Right(expected)
      )
    }
  }

  property("generated Examples blocks preserve labels, rows, cells, and order") {
    val value =
      Gen.nonEmptyListOf(Gen.alphaNumChar).map(_.mkString)

    val exampleCase = for {
      label <- Gen.option(value)
      columnCount <- Gen.choose(1, 5)
      rowCount <- Gen.choose(1, 5)
      rows <- Gen.listOfN(rowCount, Gen.listOfN(columnCount, value))
    } yield (label, rows)

    forAll(exampleCase) {
      case (label, rows) =>
        val header =
          label.fold("Examples:")(value => s"Examples: $value")

        val renderedRows =
          rows.map(_.mkString("| ", " | ", " |")).mkString("\n")

        val expectedRows =
          rows.map(values => Row(values.map(Cell.apply): _*))

        assertEquals(
          ExamplesParser
            .examplesChoiceWithTable
            .parseAll(
              s"$header\n$renderedRows"
            ),
          Right(Example(label, Some(Table(expectedRows: _*))))
        )
    }
  }

  property("LF and CRLF Examples blocks produce the same result") {
    val value =
      Gen.nonEmptyListOf(Gen.alphaNumChar).map(_.mkString)

    forAll(value, value) { (label, cell) =>
      val input =
        List(
          s"Examples: $label",
          "| value |",
          s"| $cell |"
        ).mkString("\n")

      assertEquals(
        ExamplesParser
          .examplesChoiceWithTable
          .parseAll(
            input.replace("\n", "\r\n")
          ),
        ExamplesParser.examplesChoiceWithTable.parseAll(input)
      )
    }
  }

  property("a final EOL does not change an Examples block") {
    val value =
      Gen.nonEmptyListOf(Gen.alphaNumChar).map(_.mkString)

    forAll(value, value) { (label, cell) =>
      val input =
        List(
          s"Examples: $label",
          "| value |",
          s"| $cell |"
        ).mkString("\n")

      assertEquals(
        ExamplesParser.examplesChoiceWithTable.parseAll(input + "\n"),
        ExamplesParser.examplesChoiceWithTable.parseAll(input)
      )
    }
  }

  property("cell padding does not affect an Examples block") {
    val value =
      Gen.nonEmptyListOf(Gen.alphaNumChar).map(_.mkString)

    forAll(
      value,
      value,
      Gen.choose(0, 8),
      Gen.choose(0, 8)
    ) { (label, cell, leftPadding, rightPadding) =>
      val input =
        List(
          s"Examples: $label",
          "| value |",
          s"|${" " * leftPadding}$cell${" " * rightPadding}|"
        ).mkString("\n")

      val expected =
        Example(
          Some(label),
          Some(
            Table(
              Row(Cell("value")),
              Row(Cell(cell))
            ))
        )

      assertEquals(
        ExamplesParser.examplesChoiceWithTable.parseAll(input),
        Right(expected)
      )
    }
  }

  property("whitespace around an Examples label should be ignored") {
    val value =
      Gen.nonEmptyListOf(Gen.alphaNumChar).map(_.mkString)

    forAllNoShrink(value, Gen.choose(1, 8), Gen.choose(1, 8)) {
      (label, leadingSpaces, trailingSpaces) =>
        val input =
          List(
            s"Examples:${" " * leadingSpaces}$label${" " * trailingSpaces}",
            "| value |",
            "| data  |"
          ).mkString("\n")

        val expected =
          Example(
            Some(label),
            Some(
              Table(
                Row(Cell("value")),
                Row(Cell("data"))
              ))
          )

        assertEquals(
          ExamplesParser.examplesChoiceWithTable.parseAll(input),
          Right(expected)
        )
    }
  }

  property("blank lines between the Examples header and table are ignored") {
    forAll(Gen.choose(1, 4)) { blankLineCount =>
      val blankLines = "\n" * blankLineCount
      val input =
        s"""Examples: Domestic
           |$blankLines
           || value |
           || data  |""".stripMargin

      val expected =
        Example(
          Some("Domestic"),
          Some(
            Table(
              Row(Cell("value")),
              Row(Cell("data"))
            ))
        )

      assertEquals(
        ExamplesParser
          .examplesChoiceWithTable
          .parseAll(clue(input))
          .leftMap(e => ParserDiagnose.betterMessage(e)),
        Right(expected)
      )
    }
  }

  property("escaped pipes remain inside table cells") {
    val value =
      Gen.nonEmptyListOf(Gen.alphaNumChar).map(_.mkString)

    forAllNoShrink(value, value) { (left, right) =>
      val input =
        List(
          "Examples: Escaped",
          "| value |",
          s"| $left\\|$right |"
        ).mkString("\n")

      val expected =
        Example(
          Some("Escaped"),
          Some(
            Table(
              Row(Cell("value")),
              Row(Cell(s"$left|$right"))
            ))
        )

      assertEquals(
        ExamplesParser.examplesChoiceWithTable.parseAll(clue(input)),
        Right(expected)
      )
    }
  }

  test("an Examples header without a colon retains its header context") {
    val input =
      """Examples Domestic
        || value |
        || data  |""".stripMargin

    ExamplesParser.examplesChoiceWithTable.parseAll(input) match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains("examples-header"))
      case Right(example) => fail(s"Expected parsing to fail, but parsed $example")
    }
  }

  test("a misspelled Examples header retains its header context") {
    val input =
      """Exampels: Domestic
        || value |
        || data  |""".stripMargin

    ExamplesParser.examplesChoiceWithTable.parseAll(input) match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains("examples-header"))
      case Right(example) => fail(s"Expected parsing to fail, but parsed $example")
    }
  }

  test("an Examples header at EOF may omit its table") {
    val result = ExamplesParser.examplesChoiceWithTable.parseAll("Examples:")
    result match {
      case Right(Example(label, table)) =>
        assertEquals(label, None)
        assertEquals(table, None)
      case Left(error) =>
        fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("Scenarios is an alias for Examples") {
    val input =
      """Scenarios: Domestic
        || region |
        || US     |""".stripMargin

    val expected =
      Example(
        label = Some("Domestic"),
        table = Some(
          Table(
            Row(Cell("region")),
            Row(Cell("US"))
          ))
      )

    ExamplesParser.examplesChoiceWithTable.parseAll(input) match {
      case Right(example) => assertEquals(example, expected)
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }
}
