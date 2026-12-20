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
import cats.parse.Parser as P
import cats.parse.Rfc5234.*
import com.evolutionnext.gherkin.Example
import com.evolutionnext.parser.CatsParseSupport.{endOfLine, endOfLineOrInput, text}
import com.evolutionnext.parser.table.TableParser.table

object ExamplesParser {
  private val examplesHeader: P[Unit] =
    P.string("Examples:").void.withContext("examples-header")
  private val scenariosHeader: P[Unit] =
    P.string("Scenarios:").void.withContext("examples-header")
  private val exampleOrScenarioHeader: P[Unit] = examplesHeader.backtrack | scenariosHeader

  private val exampleLine: P[Option[String]] =
    (wsp.rep0.void.with1 *> exampleOrScenarioHeader *>
      wsp.rep0.void *> endOfLineOrInput)
      .map(_ => Option.empty[String])
      .withContext("Example Line Without Label")

  private val exampleLineWithLabel: P[Option[String]] =
    (wsp.rep0.void.with1 *> exampleOrScenarioHeader *>
      wsp.rep0.void *> text <* wsp.rep0.void <* endOfLineOrInput)
      .map(s => Option(s.trim))
      .withContext("Example Line With Label")

  private val examplesChoice: P[Option[String]] =
    exampleLine.backtrack | exampleLineWithLabel

  private val exampleWithPossibleTable: P[Example] =
    ((examplesChoice <* endOfLine.rep0) ~ table.?).map {
      case (label, table) => Example(label, table)
    }

  private[parser] val examplesChoiceWithTable: P[Example] =
    exampleWithPossibleTable

}
