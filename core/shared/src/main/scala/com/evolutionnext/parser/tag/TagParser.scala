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

package com.evolutionnext.parser.tag
import cats.parse.Parser as P
import cats.parse.Parser0 as P0
import cats.parse.Rfc5234.wsp
import com.evolutionnext.gherkin.Tag
import com.evolutionnext.parser.CatsParseSupport.endOfLineOrInput

object TagParser {
  private val tagMarker: P[Unit] =
    P.char('@').void.withContext(TagError.MarkerContext)

  private val tagName: P[String] =
    (P.charWhere(ch => !ch.isWhitespace && ch != '@') ~
      P.charsWhile0(ch => !ch.isWhitespace && ch != '@'))
      .map { case (head, tail) => s"$head$tail" }
      .withContext(TagError.NameContext)

  private[parser] val tag: P[Tag] =
    (tagMarker *> tagName).map(Tag.apply)

  private val tagOnLine: P[Tag] =
    ((wsp.rep0.void.with1 *> tagMarker).backtrack *> tagName).map(Tag.apply)

  private val inlineComment: P[Unit] =
    (wsp.rep *> P.char('#') *> P.charsWhile0(ch => ch != '\n' && ch != '\r')).void

  private val tagLineEnd: P0[Unit] =
    (inlineComment.backtrack.? *> wsp.rep0.void <* endOfLineOrInput)
      .withContext(TagError.WhitespaceContext)

  private[parser] val tagLine: P[List[Tag]] =
    (tagOnLine.rep <* tagLineEnd).map(_.toList)
}
