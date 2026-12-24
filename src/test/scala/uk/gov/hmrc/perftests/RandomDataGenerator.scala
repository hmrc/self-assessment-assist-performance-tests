/*
 * Copyright 2023 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.perftests

import java.util.concurrent.atomic.AtomicLong
import scala.util.Random.nextInt

object RandomDataGenerator {

  private val invalidNinoPrefixes: Set[String] = Set("BG", "GB", "NK", "KN", "TN", "NT", "ZZ")
  private val validNinoPrefixes: Seq[String]   = for {
    first  <- 'A' to 'Z' if !"DFIQUV".contains(first)
    second <- 'A' to 'Z' if !"DFIOQUV".contains(second)
    prefix  = s"$first$second" if !invalidNinoPrefixes.contains(prefix)
  } yield prefix
  private val validNinoSuffixes: Seq[Char]     = 'A' to 'D'
  private val possibleNinoDigitSequences: Int  = 1000000
  private val ninosPerPrefix: Int              = possibleNinoDigitSequences * validNinoSuffixes.size
  private val ninoCapacity: Long               = validNinoPrefixes.size.toLong * ninosPerPrefix
  private val ninoStartingOffset: Long         = nextInt(ninoCapacity.toInt).toLong
  private val ninoCounter: AtomicLong          = new AtomicLong(0)

  /**
    * Returns random string
    * @param length number of characters required
    * @return random string of a specific length
    */
  def randomAlphanumeric(length: Int): String = scala.util.Random.alphanumeric.take(length).mkString

  def generateMtdItId: String = "XTIT" + (1 to 11).map(_ => nextInt(10)).mkString

  /**
    * Uses an atomic counter to visit each valid NINO once, starting at a random offset. Uniqueness is guaranteed within
    * one run, not across multiple.
    * The index selects a prefix, a six-digit sequence and a suffix from the available combinations.
    * @return a valid NINO
    */
  def generateNino: String = {
    val count = ninoCounter.getAndIncrement()

    require(count < ninoCapacity, "NINO generator exhausted")

    val ninoIndex = (ninoStartingOffset + count)         % ninoCapacity
    val prefix    = validNinoPrefixes((ninoIndex / ninosPerPrefix).toInt)
    val digits    = (ninoIndex / validNinoSuffixes.size) % possibleNinoDigitSequences
    val suffix    = validNinoSuffixes((ninoIndex % validNinoSuffixes.size).toInt)

    f"$prefix$digits%06d$suffix"
  }
}
