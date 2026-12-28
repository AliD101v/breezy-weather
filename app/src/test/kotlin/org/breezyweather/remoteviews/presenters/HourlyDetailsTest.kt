/*
 * This file is part of Breezy Weather.
 *
 * Breezy Weather is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by the
 * Free Software Foundation, version 3 of the License.
 *
 * Breezy Weather is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Breezy Weather. If not, see <https://www.gnu.org/licenses/>.
 */

package org.breezyweather.remoteviews.presenters

import io.kotest.matchers.shouldBe
import org.breezyweather.unit.precipitation.Precipitation.Companion.millimeters
import org.breezyweather.unit.speed.Speed
import org.breezyweather.unit.speed.Speed.Companion.metersPerSecond
import org.junit.jupiter.api.Test
import kotlin.math.sqrt

class HourlyDetailsTest {

    private val format: (Speed) -> String = { it.value.toString() }

    @Test
    fun windLabelShowsGustsWithSpeedWhenGustsAreHigher() {
        windLabel(5.metersPerSecond, 10.metersPerSecond, format) shouldBe
            "${5.metersPerSecond.value}/${10.metersPerSecond.value}"
    }

    @Test
    fun windLabelShowsSpeedOnlyWithoutHigherGusts() {
        windLabel(5.metersPerSecond, null, format) shouldBe "${5.metersPerSecond.value}"
        windLabel(5.metersPerSecond, 3.metersPerSecond, format) shouldBe "${5.metersPerSecond.value}"
    }

    @Test
    fun windLabelReturnsNullWithoutSpeed() {
        windLabel(null, 10.metersPerSecond, format) shouldBe null
    }

    @Test
    fun precipitationBarValueIsNullWithoutAmount() {
        precipitationBarValue(0.0.millimeters) shouldBe null
        precipitationBarValue(null) shouldBe null
    }

    @Test
    fun precipitationBarValueIsSquareRootOfMicrometers() {
        precipitationBarValue(2.0.millimeters) shouldBe sqrt(2000f)
    }

    @Test
    fun precipitationBarMaxFallsBackToHeavyHourly() {
        precipitationBarMax(listOf(1.0.millimeters, null)) shouldBe sqrt(15000f)
    }

    @Test
    fun precipitationBarMaxUsesLargestAmount() {
        precipitationBarMax(listOf(40.0.millimeters, 2.0.millimeters)) shouldBe sqrt(40000f)
    }

    @Test
    fun precipitationLineJoinsNonNullParts() {
        precipitationLine("40%", "1.2mm") shouldBe "40% 1.2mm"
        precipitationLine(null, "1.2mm") shouldBe "1.2mm"
        precipitationLine(null, null) shouldBe ""
    }
}
