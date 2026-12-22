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

import cats.parse.Parser

sealed trait LanguageDirectiveError extends Product with Serializable

object LanguageDirectiveError {
  case object ExpectedMarker extends LanguageDirectiveError
  case object ExpectedKeyword extends LanguageDirectiveError
  case object ExpectedColon extends LanguageDirectiveError
  case object ExpectedLanguageIdentifier extends LanguageDirectiveError
  case object UnexpectedContent extends LanguageDirectiveError

  private[languagedirective] val MarkerContext = "language-directive-marker"
  private[languagedirective] val KeywordContext = "language-directive-keyword"
  private[languagedirective] val ColonContext = "language-directive-colon"
  private[languagedirective] val IdentifierContext = "language-directive-identifier"
  private[languagedirective] val UnexpectedContentContext =
    "language-directive-unexpected-content"

  def unapply(parserError: Parser.Error): Option[LanguageDirectiveError] = {
    val contexts = parserError.expected.toList.flatMap(_.context)

    contexts.collectFirst {
      case UnexpectedContentContext => UnexpectedContent
      case IdentifierContext => ExpectedLanguageIdentifier
      case ColonContext => ExpectedColon
      case KeywordContext => ExpectedKeyword
      case MarkerContext => ExpectedMarker
    }
  }
}
