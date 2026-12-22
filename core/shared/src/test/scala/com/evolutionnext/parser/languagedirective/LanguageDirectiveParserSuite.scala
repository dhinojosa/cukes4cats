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

package com.evolutionnext.parser.languagedirective

import com.evolutionnext.parser.ParserDiagnose
import munit.ScalaCheckSuite
import org.scalacheck.Gen
import org.scalacheck.Prop.forAll

class LanguageDirectiveParserSuite extends ScalaCheckSuite {
  test("parse a language directive") {
    LanguageDirectiveParser.languageDirective.parseAll("# language: fr") match {
      case Right(languageIdentifier) => assertEquals(languageIdentifier, "fr")
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("parse a language directive with indentation and horizontal whitespace") {
    LanguageDirectiveParser.languageDirective.parseAll("\t #\tlanguage \t: \tfr ") match {
      case Right(languageIdentifier) => assertEquals(languageIdentifier, "fr")
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("parse a hyphenated language identifier") {
    LanguageDirectiveParser.languageDirective.parseAll("# language: zh-CN") match {
      case Right(languageIdentifier) => assertEquals(languageIdentifier, "zh-CN")
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("consume the line ending after a language directive") {
    val input = "# language: fr\nFonctionnalite: Calculatrice"

    LanguageDirectiveParser.languageDirective.parse(input) match {
      case Right((remainder, languageIdentifier)) =>
        assertEquals(languageIdentifier, "fr")
        assertEquals(remainder, "Fonctionnalite: Calculatrice")
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  property("LF and CRLF language directives produce the same result") {
    val languageIdentifier =
      Gen.nonEmptyListOf(Gen.alphaChar).map(_.mkString)

    forAll(languageIdentifier) { generatedLanguageIdentifier =>
      val directive = s"# language: $generatedLanguageIdentifier"

      assertEquals(
        LanguageDirectiveParser.languageDirective.parseAll(s"$directive\r\n"),
        LanguageDirectiveParser.languageDirective.parseAll(s"$directive\n")
      )
    }
  }

  test("a missing marker is rejected") {
    LanguageDirectiveParser.languageDirective.parseAll("language: fr") match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains(LanguageDirectiveError.MarkerContext))
      case Right(languageIdentifier) =>
        fail(s"Expected a parse error, but parsed $languageIdentifier")
    }
  }

  test("a missing language keyword is rejected") {
    LanguageDirectiveParser.languageDirective.parseAll("# fr") match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains(LanguageDirectiveError.KeywordContext))
      case Right(languageIdentifier) =>
        fail(s"Expected a parse error, but parsed $languageIdentifier")
    }
  }

  test("a missing colon is rejected") {
    LanguageDirectiveParser.languageDirective.parseAll("# language fr") match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains(LanguageDirectiveError.ColonContext))
      case Right(languageIdentifier) =>
        fail(s"Expected a parse error, but parsed $languageIdentifier")
    }
  }

  test("a missing language identifier is rejected") {
    LanguageDirectiveParser.languageDirective.parseAll("# language:") match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains(LanguageDirectiveError.IdentifierContext))
      case Right(languageIdentifier) =>
        fail(s"Expected a parse error, but parsed $languageIdentifier")
    }
  }

  test("content after the language identifier is rejected") {
    LanguageDirectiveParser.languageDirective.parseAll("# language: fr extra") match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains(LanguageDirectiveError.UnexpectedContentContext))
      case Right(languageIdentifier) =>
        fail(s"Expected a parse error, but parsed $languageIdentifier")
    }
  }

  test("characters outside the language identifier grammar are rejected") {
    LanguageDirectiveParser.languageDirective.parseAll("# language: fr2") match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains(LanguageDirectiveError.UnexpectedContentContext))
      case Right(languageIdentifier) =>
        fail(s"Expected a parse error, but parsed $languageIdentifier")
    }
  }
}
