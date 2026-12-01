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

import cats.parse.Rfc5234.*
import cats.parse.{Parser as P, Parser0 as P0}
import com.evolutionnext.gherkin.*
import com.evolutionnext.parser.CatsParseSupport.*
import com.evolutionnext.parser.background.BackgroundParser.background
import com.evolutionnext.parser.rule.RuleParser.rule
import com.evolutionnext.parser.scenario.ScenarioParser.scenario
import com.evolutionnext.parser.scenariooutline.ScenarioOutlineParser.scenarioOutline
import com.evolutionnext.parser.tag.TagParser.tagLine

object FeatureParser {
  private val blankLines: P0[Unit] =
    endOfLine.rep0.void

  private[parser] val featureHeader: P[String] =
    (wsp.rep0.void.with1 *>
      P.string("Feature:").void *>
      spaces0 *>
      text.map(_.trim) <*
      endOfLineOrInput).withContext("feature-header")

  private val featureElement: P[FeatureElement] =
    scenarioOutline.backtrack.orElse(scenario)

  private val featureTags: P0[List[Tag]] =
    (blankLines *> tagLine.rep0 <* blankLines).map(_.flatten)

  private val backgroundBlock: P0[Option[Background]] =
    (background <* blankLines).backtrack.?

  private val featureElements: P0[List[FeatureElement]] =
    (featureElement <* blankLines).backtrack.rep0

  private val rules: P0[List[Rule]] =
    (rule <* blankLines).rep0

  val feature: P[Feature] =
    (featureTags.with1 ~
      (featureHeader <* blankLines) ~
      backgroundBlock ~
      featureElements ~
      rules <* P.end).map {
      case ((((tags, name), background), featureElements), rules) =>
        Feature(
          tags = tags,
          name = name,
          background = background,
          featureElements = featureElements,
          rules = rules
        )
    }

  def parse(content: String): Either[P.Error, Feature] = {
    feature.parseAll(content)
  }
}
