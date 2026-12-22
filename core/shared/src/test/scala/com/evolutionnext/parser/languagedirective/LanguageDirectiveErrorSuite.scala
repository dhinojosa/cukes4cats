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

import cats.data.NonEmptyList
import cats.parse.Parser
import cats.parse.Parser.Expectation.{OneOfStr, WithContext}
import munit.ScalaCheckSuite

class LanguageDirectiveErrorSuite extends ScalaCheckSuite {
  private def parserError(context: String): Parser.Error =
    Parser.Error(
      3,
      NonEmptyList.one(WithContext(context, OneOfStr(2, Nil)))
    )

  test("convert a language-directive-marker Parser.Error to ExpectedMarker") {
    assertEquals(
      LanguageDirectiveError.unapply(
        parserError(LanguageDirectiveError.MarkerContext)
      ),
      Some(LanguageDirectiveError.ExpectedMarker)
    )
  }

  test("convert a language-directive-keyword Parser.Error to ExpectedKeyword") {
    assertEquals(
      LanguageDirectiveError.unapply(
        parserError(LanguageDirectiveError.KeywordContext)
      ),
      Some(LanguageDirectiveError.ExpectedKeyword)
    )
  }

  test("convert a language-directive-colon Parser.Error to ExpectedColon") {
    assertEquals(
      LanguageDirectiveError.unapply(
        parserError(LanguageDirectiveError.ColonContext)
      ),
      Some(LanguageDirectiveError.ExpectedColon)
    )
  }

  test("convert a language-directive-identifier Parser.Error to ExpectedLanguageIdentifier") {
    assertEquals(
      LanguageDirectiveError.unapply(
        parserError(LanguageDirectiveError.IdentifierContext)
      ),
      Some(LanguageDirectiveError.ExpectedLanguageIdentifier)
    )
  }

  test("convert unexpected content after an identifier to UnexpectedContent") {
    assertEquals(
      LanguageDirectiveError.unapply(
        parserError(LanguageDirectiveError.UnexpectedContentContext)
      ),
      Some(LanguageDirectiveError.UnexpectedContent)
    )
  }

  test("do not convert an unrelated Parser.Error") {
    val unrelatedError = Parser.Error(3, NonEmptyList.one(OneOfStr(2, Nil)))

    assertEquals(LanguageDirectiveError.unapply(unrelatedError), None)
  }
}
