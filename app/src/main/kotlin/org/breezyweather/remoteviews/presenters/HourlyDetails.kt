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

import org.breezyweather.unit.precipitation.Precipitation
import org.breezyweather.unit.precipitation.Precipitation.Companion.millimeters
import org.breezyweather.unit.speed.Speed
import kotlin.math.sqrt
import breezyweather.domain.weather.model.Precipitation as DomainPrecipitation

/**
 * Wind speed label for the hourly widget and notification, e.g. "5/10" when gusts are higher.
 */
internal fun windLabel(speed: Speed?, gusts: Speed?, format: (Speed) -> String): String? {
    speed ?: return null
    return if (gusts != null && gusts > speed) {
        "${format(speed)}/${format(gusts)}"
    } else {
        format(speed)
    }
}

/**
 * Bar value for a precipitation amount, or null when there is nothing to show.
 * Square root scale, so that light rain and snow remain visible.
 */
internal fun precipitationBarValue(amount: Precipitation?): Float? {
    if (amount == null || amount.value <= 0L) {
        return null
    }
    return sqrt(amount.value.toFloat())
}

/**
 * Highest bar value to use, ensuring heavy hourly precipitation reaches the top of the chart.
 */
internal fun precipitationBarMax(amounts: List<Precipitation?>): Float {
    val heaviestAmount = amounts.mapNotNull { it?.value }.maxOrNull()?.toDouble() ?: 0.0
    return sqrt(
        maxOf(
            DomainPrecipitation.PRECIPITATION_HOURLY_HEAVY.millimeters.inMicrometers,
            heaviestAmount
        ).toFloat()
    )
}

/**
 * Single line joining the non-null parts, e.g. "40% 1.2mm".
 */
internal fun precipitationLine(chance: String?, amount: String?): String =
    listOfNotNull(chance, amount).joinToString(" ")
