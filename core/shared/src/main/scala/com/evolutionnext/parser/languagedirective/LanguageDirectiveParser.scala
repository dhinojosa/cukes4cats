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

import cats.parse.Parser as P
import cats.parse.Rfc5234.{alpha, wsp}
import com.evolutionnext.parser.CatsParseSupport.endOfLineOrInput

object LanguageDirectiveParser {
  private val marker: P[Unit] =
    P.char('#').void.withContext(LanguageDirectiveError.MarkerContext)

  private val keyword: P[Unit] =
    P.string("language").void.withContext(LanguageDirectiveError.KeywordContext)

  private val separator: P[Unit] =
    P.char(':').void.withContext(LanguageDirectiveError.ColonContext)

  private val language: P[String] =
    alpha
      .orElse(P.charIn("-_"))
      .rep
      .string
      .withContext(LanguageDirectiveError.IdentifierContext)

  private val lineEnd =
    endOfLineOrInput.withContext(LanguageDirectiveError.UnexpectedContentContext)

  private[parser] val languageDirective: P[String] =
    wsp.rep0.void.with1 *>
      marker *>
      wsp.rep0.void *>
      keyword *>
      wsp.rep0.void *>
      separator *>
      wsp.rep0.void *>
      language <*
      wsp.rep0.void <*
      lineEnd
}
