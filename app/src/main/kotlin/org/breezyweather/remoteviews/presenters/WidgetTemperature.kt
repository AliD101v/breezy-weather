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

import breezyweather.domain.weather.model.Temperature
import org.breezyweather.unit.temperature.Temperature as UnitTemperature

/**
 * Temperature to display in a widget, honoring the "use feels like" option.
 * When enabled, feels like is used, falling back to the actual temperature when
 * there is no feels like value.
 */
internal fun Temperature.toWidgetTemperature(useFeelsLike: Boolean): UnitTemperature? =
    if (useFeelsLike) {
        feelsLikeTemperature ?: temperature
    } else {
        temperature
    }
