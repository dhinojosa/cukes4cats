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

package com.evolutionnext.parser.step
import cats.parse.Parser as P
import cats.parse.Rfc5234.*
import com.evolutionnext.gherkin.StepArgument.DataTable
import com.evolutionnext.gherkin.{Step, StepKeyword}
import com.evolutionnext.parser.CatsParseSupport.{endOfLineOrInput, text}
import com.evolutionnext.parser.docstring.DocStringParser.docString
import com.evolutionnext.parser.table.TableParser.table

object StepParser {
  private def stepLine(prefix: String, keyword: StepKeyword): P[Step] = {
    val stepKeyword: P[Unit] =
      (P.string(prefix) <* P.char(' ')).withContext(StepError.KeywordContext)

    val stepPrefix: P[String] =
      wsp.rep0.void.with1 *> stepKeyword *> text <* endOfLineOrInput

    val stepWithTable: P[Step] =
      (stepPrefix ~ table).map {
        case (stepText, parsedTable) =>
          Step(keyword, stepText.trim, Option(DataTable(parsedTable)))
      }

    val stepWithDocString: P[Step] =
      (stepPrefix ~ docString).map {
        case (stepText, docString) =>
          Step(keyword = keyword, text = stepText.trim, stepArgument = Option(docString))
      }

    val stepWithoutTable: P[Step] =
      stepPrefix.map { stepText => Step(keyword, stepText.trim, None) }

    stepWithTable.backtrack.orElse(stepWithDocString.backtrack).orElse(stepWithoutTable)
  }

  private[parser] val step: P[Step] =
    stepLine("Given", StepKeyword.Given)
      .backtrack
      .orElse(stepLine("When", StepKeyword.When).backtrack)
      .orElse(stepLine("Then", StepKeyword.Then).backtrack)
      .orElse(stepLine("And", StepKeyword.And).backtrack)
      .orElse(stepLine("But", StepKeyword.But))
}
