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

package com.evolutionnext.parser.feature

import cats.parse.Parser
import com.evolutionnext.gherkin.*
import com.evolutionnext.gherkin.FeatureElement.Scenario
import com.evolutionnext.parser.ParserDiagnose
import munit.ScalaCheckSuite

class FeatureParserSuite extends ScalaCheckSuite {
  test("canary test") {
    assert(true)
  }

  test("basic parse with annotation") {
    val string =
      """@Foo
        |Feature: Basic arithmetic
        |
        |    Scenario: Add two numbers
        |        Given the number 2
        |        And the number 3
        |        When I add the numbers
        |        Then the result should be 5
        |""".stripMargin

    val eitherFeature: Either[Parser.Error, Feature] = FeatureParser.parse(string)
    val feature = eitherFeature match {
      case Right(feature) => feature
      case Left(error) => fail(s"could not parse feature: $error")
    }
    assertEquals(feature.tags, List(Tag("Foo")))
    assertEquals(feature.name, "Basic arithmetic")
    assert(feature.featureElements.nonEmpty)
    val featureElement = feature.featureElements.head
    val scenario = featureElement match {
      case s: FeatureElement.Scenario => s
      case _ => fail("Expected a scenario")
    }
    assertEquals(scenario.name, "Add two numbers")
    assertEquals(scenario.steps.size, 4)
  }

  test("a Feature retains a second Scenario with no Steps") {
    val input =
      """Feature: Baking
        |
        |  Scenario: A valid Scenario
        |    Given some flour
        |
        |  Scenario: A Scenario without steps
        |""".stripMargin

    FeatureParser.parse(input) match {
      case Right(feature) =>
        assertEquals(feature.featureElements.length, 2)
        feature.featureElements(1) match {
          case Scenario(_, name, steps) =>
            assertEquals(name, "A Scenario without steps")
            assertEquals(steps, Nil)
          case other => fail(s"Expected a Scenario, but parsed $other")
        }
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }
}
