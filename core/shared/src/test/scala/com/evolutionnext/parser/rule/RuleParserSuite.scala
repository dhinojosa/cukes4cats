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

package com.evolutionnext.parser.rule

import cats.data.NonEmptyList
import com.evolutionnext.gherkin.FeatureElement.Scenario
import com.evolutionnext.gherkin.StepKeyword.{Given, When}
import com.evolutionnext.gherkin.{FeatureElement, Rule, Step, StepKeyword}
import com.evolutionnext.parser.ParserDiagnose
import munit.ScalaCheckSuite

class RuleParserSuite extends ScalaCheckSuite {
  private val RuleHeaderContext = "rule-header"
  private val RuleBodyContext = "rule-body"

  test("a Rule with one Scenario retains its Scenario and steps") {
    val text =
      """Rule: Make tortillas
        |
        |   Scenario: Mixing the ingredients
        |     Given flour
        |     And water
        |     When mixed in a bowl
        |     Then it is ready to be made""".stripMargin

    RuleParser.rule.parseAll(text) match {
      case Right(rule) =>
        assertEquals(rule.text, "Make tortillas")
        assertEquals(rule.featureElements.length, 1)
        rule.featureElements.head match {
          case FeatureElement.Scenario(tags, name, steps) =>
            assertEquals(tags, Nil)
            assertEquals(name, "Mixing the ingredients")
            assertEquals(
              steps.map(step => (step.keyword, step.text)),
              List(
                StepKeyword.Given -> "flour",
                StepKeyword.And -> "water",
                StepKeyword.When -> "mixed in a bowl",
                StepKeyword.Then -> "it is ready to be made"
              )
            )
          case other => fail(s"Expected a Scenario, but parsed $other")
        }
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("a Rule retains multiple Scenarios in source order") {
    val text =
      """Rule: Make tortillas
        |
        |  Scenario: Mixing the ingredients
        |    Given flour
        |
        |  Scenario: Cooking the tortilla
        |    When the tortilla is cooked""".stripMargin

    RuleParser.rule.parseAll(text) match {
      case Right(rule) =>
        val scenarioNames = rule.featureElements.toList.map {
          case FeatureElement.Scenario(_, name, _) => name
          case other => fail(s"Expected a Scenario, but parsed $other")
        }
        assertEquals(scenarioNames, List("Mixing the ingredients", "Cooking the tortilla"))
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("a Rule can contain a Scenario Outline") {
    val text =
      """Rule: Apply discounts
        |
        |  Scenario Outline: Apply a discount to a subtotal
        |    Given a subtotal of <subtotal>
        |    Then the final total should be <total>
        |
        |    Examples:
        |      | subtotal | total |
        |      | 100.00   | 90.00 |""".stripMargin

    RuleParser.rule.parseAll(text) match {
      case Right(rule) =>
        rule.featureElements.head match {
          case FeatureElement.ScenarioOutline(tags, name, steps, examples) =>
            assertEquals(tags, Nil)
            assertEquals(name, "Apply a discount to a subtotal")
            assertEquals(steps.length, 2)
            assertEquals(examples.length, 1)
          case other => fail(s"Expected a Scenario Outline, but parsed $other")
        }
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("LF and CRLF Rules produce the same result") {
    val lf =
      """Rule: Make tortillas
        |
        |  Scenario: Mixing the ingredients
        |    Given flour""".stripMargin
    val crlf = lf.replace("\n", "\r\n")

    (RuleParser.rule.parseAll(lf), RuleParser.rule.parseAll(crlf)) match {
      case (Right(lfRule), Right(crlfRule)) => assertEquals(crlfRule, lfRule)
      case (Left(error), _) => fail(ParserDiagnose.betterMessage(error))
      case (_, Left(error)) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("tabs may indent a Rule and its contents") {
    val text =
      "Rule:\tMake tortillas\n\n\tScenario: Mixing the ingredients\n\t\tGiven flour"

    RuleParser.rule.parseAll(text) match {
      case Right(rule) =>
        assertEquals(rule.text, "Make tortillas")
        rule.featureElements.head match {
          case FeatureElement.Scenario(_, name, _) =>
            assertEquals(name, "Mixing the ingredients")
          case other => fail(s"Expected a Scenario, but parsed $other")
        }
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("a Rule with one Scenario accepts one trailing LF") {
    val text =
      """Rule: Make tortillas
        |
        |   Scenario: Mixing the ingredients
        |     Given flour
        |     And water
        |     When mixed in a bowl
        |     Then it is ready to be made
        |""".stripMargin
    val result = RuleParser.rule.parseAll(text)
    result match {
      case Right(Rule(text, _)) => assertEquals(text, "Make tortillas")
      case Left(error) => fail(ParserDiagnose.betterMessage(error))
    }
  }

  test("a misspelled Rule keyword reports the Rule header context") {
    val text =
      """Rul: Make tortillas
        |
        |  Scenario: Mixing the ingredients
        |    Given flour""".stripMargin

    RuleParser.rule.parseAll(text) match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains(RuleHeaderContext))
      case Right(rule) => fail(s"Expected parsing to fail, but parsed $rule")
    }
  }

  test("a Rule header without a colon reports the Rule header context") {
    val text =
      """Rule Make tortillas
        |
        |  Scenario: Mixing the ingredients
        |    Given flour""".stripMargin

    RuleParser.rule.parseAll(text) match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains(RuleHeaderContext))
      case Right(rule) => fail(s"Expected parsing to fail, but parsed $rule")
    }
  }

  test("Scenario text on the Rule header line is part of a Rule with a missing body") {
    val text =
      """Rule: Make tortillas Scenario: Mixing the ingredients
        |  Given flour""".stripMargin

    RuleParser.rule.parseAll(text) match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains(RuleBodyContext))
      case Right(rule) => fail(s"Expected parsing to fail, but parsed $rule")
    }
  }

  test("a Rule without a Scenario reports the Rule body context") {
    RuleParser.rule.parseAll("Rule: Make tortillas\n") match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains(RuleBodyContext))
      case Right(rule) => fail(s"Expected parsing to fail, but parsed $rule")
    }
  }

  test("a malformed first Scenario retains its Scenario context") {
    val text =
      """Rule: Make tortillas
        |
        |  Scenaro: Mixing the ingredients
        |    Given flour""".stripMargin

    RuleParser.rule.parseAll(text) match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains("scenario"))
      case Right(rule) => fail(s"Expected parsing to fail, but parsed $rule")
    }
  }

  test("a malformed second Scenario retains its Scenario context") {
    val text =
      """Rule: Make tortillas
        |
        |  Scenario: Mixing the ingredients
        |    Given flour
        |
        |  Scenaro: Cooking the tortilla
        |    When the tortilla is cooked""".stripMargin

    RuleParser.rule.parseAll(text) match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains("scenario"))
      case Right(rule) => fail(s"Expected parsing to fail, but parsed $rule")
    }
  }

  test("a rule that has spaces in front of rule") {
    val text =
      """   Rule: Make tortillas
        |
        |     Scenario: Mixing the ingredients
        |       Given flour
        |
        |     Scenario: Cooking the tortilla
        |       When the tortilla is cooked""".stripMargin

    RuleParser.rule.parseAll(text) match {
      case Left(_) =>
        fail(s"Expected parsing to succeed")
      case Right(rule) =>
        assertEquals(
          clue(rule),
          Rule(
            "Make tortillas",
            NonEmptyList.of(
              Scenario(Nil, "Mixing the ingredients", List(Step(Given, "flour", None))),
              Scenario(
                Nil,
                "Cooking the tortilla",
                List(Step(When, "the tortilla is cooked", None)))
            )
          )
        )
    }
  }

  test("a Rule stops before the next Rule") {
    val input =
      s"""Rule: First rule
         |  Scenario: First scenario
         |    Given something
         |Rule: Second rule""".stripMargin

    RuleParser.rule.parse(input) match {
      case Right((remainder, rule)) =>
        assertEquals(rule.text, "First rule")
        assertEquals(remainder, "Rule: Second rule")

      case Left(error) =>
        fail(ParserDiagnose.betterMessage(error))
    }
  }
}
