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

import breezyweather.domain.weather.model.Alert
import breezyweather.domain.weather.reference.AlertSeverity
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class AlertIconTest {

    private fun alert(severity: AlertSeverity, color: Int) = Alert(
        alertId = "a",
        severity = severity,
        color = color
    )

    @Test
    fun emptyListReturnsNull() {
        emptyList<Alert>().toAlertIconLevel() shouldBe null
    }

    @Test
    fun alertColorBeatsSeverity() {
        alert(AlertSeverity.SEVERE, 0xFFF4CF00.toInt()).toAlertIconLevel() shouldBe AlertIconLevel.YELLOW
    }

    @Test
    fun orangeColorMapsToOrange() {
        alert(AlertSeverity.SEVERE, 0xFFF08C11.toInt()).toAlertIconLevel() shouldBe AlertIconLevel.ORANGE
    }

    @Test
    fun redColorMapsToRed() {
        alert(AlertSeverity.SEVERE, 0xFFFF0000.toInt()).toAlertIconLevel() shouldBe AlertIconLevel.RED
    }

    @Test
    fun blueColorFallsBackToSeverity() {
        alert(AlertSeverity.MINOR, 0xFF399CC7.toInt()).toAlertIconLevel() shouldBe AlertIconLevel.YELLOW
    }

    @Test
    fun nonWarmColorsFallBackToSeverity() {
        alert(AlertSeverity.EXTREME, 0xFF800080.toInt()).toAlertIconLevel() shouldBe AlertIconLevel.RED
        alert(AlertSeverity.SEVERE, 0xFF808080.toInt()).toAlertIconLevel() shouldBe AlertIconLevel.ORANGE
    }

    @Test
    fun mixedAlertsReturnHighestLevel() {
        listOf(
            alert(AlertSeverity.SEVERE, 0xFFF4CF00.toInt()),
            alert(AlertSeverity.EXTREME, 0xFFFF0000.toInt()),
            alert(AlertSeverity.SEVERE, 0xFFF08C11.toInt())
        ).toAlertIconLevel() shouldBe AlertIconLevel.RED
    }
}
