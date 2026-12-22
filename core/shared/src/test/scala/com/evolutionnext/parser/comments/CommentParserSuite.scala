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

package com.evolutionnext.parser.comments

import com.evolutionnext.parser.ParserDiagnose
import munit.ScalaCheckSuite
import org.scalacheck.Gen
import org.scalacheck.Prop.forAll

class CommentParserSuite extends ScalaCheckSuite {
  test("parse a comment") {
    CommentParser.comment.parseAll("# a comment") match {
      case Right(result) => assertEquals(result, ())
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("parse an empty comment") {
    CommentParser.comment.parseAll("#") match {
      case Right(result) => assertEquals(result, ())
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("parse an indented comment") {
    CommentParser.comment.parseAll(" \t  # an indented comment") match {
      case Right(result) => assertEquals(result, ())
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("comment text may contain Gherkin syntax") {
    CommentParser.comment.parseAll("# Scenario: @ignored | data | \"\"\"") match {
      case Right(result) => assertEquals(result, ())
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("consume the line ending after a comment") {
    val input = "# a comment\nScenario: A scenario"

    CommentParser.comment.parse(input) match {
      case Right((remainder, result)) =>
        assertEquals(result, ())
        assertEquals(remainder, "Scenario: A scenario")
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  property("LF and CRLF comments produce the same result") {
    val commentText =
      Gen.listOf(Gen.alphaNumChar).map(_.mkString)

    forAll(commentText) { comment =>
      assertEquals(
        CommentParser.comment.parseAll(s"# $comment\r\n"),
        CommentParser.comment.parseAll(s"# $comment\n")
      )
    }
  }

  test("inline comments are rejected") {
    CommentParser.comment.parseAll("Scenario: A scenario # comment") match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains("comment-marker"))
      case Right(result) => fail(s"Expected a parse error, but parsed $result")
    }
  }

  test("text without a comment marker is rejected") {
    CommentParser.comment.parseAll("a comment") match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains("comment-marker"))
      case Right(result) => fail(s"Expected a parse error, but parsed $result")
    }
  }
}
