package com.evolutionnext.parser.examples

import cats.parse.Parser
import com.evolutionnext.parser.examples.ExamplesError.*

trait ExamplesError extends Product with Serializable

object ExamplesError {
  case object InvalidError extends ExamplesError
  def unapply(parserError: Parser.Error): Option[ExamplesError] = {
    parserError match {
      case Parser.Error(_, nonEmptyList) =>
        val contexts = nonEmptyList.toList.flatMap(_.context)
        Option.when(contexts.contains("examples-header"))(InvalidError)
      case _ => Option.empty[ExamplesError]
    }
  }
}
