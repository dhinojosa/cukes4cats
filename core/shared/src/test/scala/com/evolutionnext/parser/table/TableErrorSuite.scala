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

import cats.data.NonEmptyList
import cats.parse.Parser
import cats.parse.Parser.Expectation.{OneOfStr, WithContext}
import munit.ScalaCheckSuite

class TableErrorSuite extends ScalaCheckSuite {
  private def parserError(context: String): Parser.Error =
    Parser.Error(
      3,
      NonEmptyList.one(WithContext(context, OneOfStr(2, Nil)))
    )

  test("convert a table-expected-row Parser.Error to ExpectedRow") {
    assertEquals(
      TableError.unapply(parserError(TableError.ExpectedRowContext)),
      Some(TableError.ExpectedRow)
    )
  }

  test("convert a table-unterminated-row Parser.Error to UnterminatedRow") {
    assertEquals(
      TableError.unapply(parserError(TableError.UnterminatedRowContext)),
      Some(TableError.UnterminatedRow)
    )
  }

  test("convert a table-inconsistent-cell-count Parser.Error to InconsistentCellCount") {
    assertEquals(
      TableError.unapply(parserError(TableError.InconsistentCellCountContext)),
      Some(TableError.InconsistentCellCount)
    )
  }

  test("do not convert an unrelated Parser.Error") {
    val unrelatedError = Parser.Error(3, NonEmptyList.one(OneOfStr(2, Nil)))

    assertEquals(TableError.unapply(unrelatedError), None)
  }
}
