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

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import breezyweather.domain.weather.model.Alert
import breezyweather.domain.weather.reference.AlertSeverity
import org.breezyweather.R
import kotlin.math.max
import kotlin.math.min

internal enum class AlertIconLevel(@DrawableRes val iconId: Int) {
    YELLOW(R.drawable.ic_widget_alert_yellow),
    ORANGE(R.drawable.ic_widget_alert_orange),
    RED(R.drawable.ic_widget_alert_red),
}

/**
 * The source's own color wins over severity, because some sources (e.g. Environment Canada) have
 * yellow, orange and red warnings that all share the same severity. The hue is computed with bit
 * operations, so this works on the JVM without android.graphics.Color.
 */
internal fun Alert.toAlertIconLevel(): AlertIconLevel {
    val red = (color shr 16) and 0xFF
    val green = (color shr 8) and 0xFF
    val blue = color and 0xFF
    val maxValue = max(max(red, green), blue)
    val minValue = min(min(red, green), blue)
    val delta = maxValue - minValue
    val saturation = if (maxValue == 0) 0.0 else delta.toDouble() / maxValue.toDouble()
    val value = maxValue.toDouble() / 255.0
    if (saturation >= 0.4 && value >= 0.4) {
        val hue = when {
            delta == 0 -> 0.0
            maxValue == red -> 60.0 * ((((green - blue).toDouble() / delta) % 6.0 + 6.0) % 6.0)
            maxValue == green -> 60.0 * ((((blue - red).toDouble() / delta) + 2.0) % 6.0)
            else -> 60.0 * ((((red - green).toDouble() / delta) + 4.0) % 6.0)
        }
        if (hue < 15.0 || hue >= 345.0) {
            return AlertIconLevel.RED
        }
        if (hue < 42.0) {
            return AlertIconLevel.ORANGE
        }
        if (hue < 70.0) {
            return AlertIconLevel.YELLOW
        }
    }
    return when (severity) {
        AlertSeverity.EXTREME -> AlertIconLevel.RED
        AlertSeverity.SEVERE -> AlertIconLevel.ORANGE
        else -> AlertIconLevel.YELLOW
    }
}

internal fun List<Alert>.toAlertIconLevel(): AlertIconLevel? =
    if (isEmpty()) {
        null
    } else {
        maxOf { alert -> alert.toAlertIconLevel() }
    }

internal fun RemoteViews.setAlertIcon(viewId: Int, level: AlertIconLevel?) {
    if (level == null) {
        setViewVisibility(viewId, View.GONE)
    } else {
        setImageViewResource(viewId, level.iconId)
        setViewVisibility(viewId, View.VISIBLE)
    }
}

/**
 * Draws the alert warning icon of the given level in the top left corner of a mutable copy of this
 * bitmap, at 40 % of its width and height.
 */
internal fun Bitmap.withAlertBadge(context: Context, level: AlertIconLevel): Bitmap {
    val badge = ContextCompat.getDrawable(context, level.iconId) ?: return this
    val result = copy(Bitmap.Config.ARGB_8888, true)
    val canvas = Canvas(result)
    badge.setBounds(0, 0, (width * 0.4f).toInt(), (height * 0.4f).toInt())
    badge.draw(canvas)
    return result
}
