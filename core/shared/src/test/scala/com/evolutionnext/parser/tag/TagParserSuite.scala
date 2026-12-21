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

import com.evolutionnext.gherkin.Tag
import com.evolutionnext.parser.ParserDiagnose
import munit.ScalaCheckSuite

class TagParserSuite extends ScalaCheckSuite {
  test("parse a single tag") {
    val text = "@food"
    val result = TagParser.tag.parseAll(text)
    result match {
      case Right(tag) => assertEquals(tag, Tag("food"))
      case Left(parseError) => fail(ParserDiagnose.betterMessage(parseError))
    }
  }

  test("parse a tag list") {
    val text = "@food @drink"
    val result = TagParser.tagLine.parseAll(text)
    result match {
      case Right(list) => assertEquals(list, List(Tag("food"), Tag("drink")))
      case Left(parseError) => fail(ParserDiagnose.betterMessage(parseError))
    }
  }

  test("parse a tag list with space indentation") {
    val text = "           @food @drink"
    val result = TagParser.tagLine.parseAll(text)
    result match {
      case Right(list) => assertEquals(list, List(Tag("food"), Tag("drink")))
      case Left(parseError) => fail(ParserDiagnose.betterMessage(parseError))
    }
  }

  test("parse a tag list with tag indentation") {
    val text = "\t\t\t@food @drink"
    val result = TagParser.tagLine.parseAll(text)
    result match {
      case Right(list) => assertEquals(list, List(Tag("food"), Tag("drink")))
      case Left(parseError) => fail(ParserDiagnose.betterMessage(parseError))
    }
  }

  test("parse tags separated by multiple spaces and tabs") {
    val text = "@food   \t@drink"

    TagParser.tagLine.parseAll(text) match {
      case Right(tags) => assertEquals(tags, List(Tag("food"), Tag("drink")))
      case Left(parseError) => fail(ParserDiagnose.betterMessage(parseError))
    }
  }

  test("parse adjacent tags") {
    TagParser.tagLine.parseAll("@food@drink") match {
      case Right(tags) => assertEquals(tags, List(Tag("food"), Tag("drink")))
      case Left(parseError) => fail(ParserDiagnose.betterMessage(parseError))
    }
  }

  test("ignore an inline comment after the tags") {
    TagParser.tagLine.parseAll("@food @drink # served together") match {
      case Right(tags) => assertEquals(tags, List(Tag("food"), Tag("drink")))
      case Left(parseError) => fail(ParserDiagnose.betterMessage(parseError))
    }
  }

  test("a tag without an at sign retains the tag-marker context") {
    TagParser.tagLine.parseAll("food") match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains(TagError.MarkerContext))
      case Right(tags) => fail(s"Expected a parse error, but parsed $tags")
    }
  }

  test("an at sign without a tag name retains the tag-name context") {
    TagParser.tagLine.parseAll("@") match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains(TagError.NameContext))
      case Right(tags) => fail(s"Expected a parse error, but parsed $tags")
    }
  }

  test("whitespace within a tag retains the tag-whitespace context") {
    TagParser.tagLine.parseAll("@a tag containing whitespace") match {
      case Left(error) =>
        val contexts = error.expected.toList.flatMap(_.context)
        assert(clue(contexts).contains(TagError.WhitespaceContext))
      case Right(tags) => fail(s"Expected a parse error, but parsed $tags")
    }
  }
}
