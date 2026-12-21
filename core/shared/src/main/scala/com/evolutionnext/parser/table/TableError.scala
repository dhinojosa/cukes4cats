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

package com.evolutionnext.parser.table

import cats.parse.Parser

sealed trait TableError extends Product with Serializable

object TableError {
  case object ExpectedRow extends TableError
  case object UnterminatedRow extends TableError
  case object InconsistentCellCount extends TableError

  private[table] val ExpectedRowContext = "table-expected-row"
  private[table] val UnterminatedRowContext = "table-unterminated-row"
  private[table] val InconsistentCellCountContext = "table-inconsistent-cell-count"

  def unapply(parserError: Parser.Error): Option[TableError] = {
    val contexts = parserError.expected.toList.flatMap(_.context)

    if (contexts.contains(InconsistentCellCountContext)) Some(InconsistentCellCount)
    else if (contexts.contains(UnterminatedRowContext)) Some(UnterminatedRow)
    else if (contexts.contains(ExpectedRowContext)) Some(ExpectedRow)
    else None
  }
}
