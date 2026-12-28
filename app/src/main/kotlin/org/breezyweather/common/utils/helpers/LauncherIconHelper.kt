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

package org.breezyweather.common.utils.helpers

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.annotation.StringRes
import org.breezyweather.R

/**
 * Launcher icons of fork builds. Each one is an activity alias declared in src/fork/AndroidManifest.xml.
 */
enum class LauncherIcon(
    private val alias: String,
    @StringRes val nameId: Int,
) {
    DAYBREAK("Daybreak", R.string.settings_appearance_launcher_icon_daybreak),
    ECLIPSE("Eclipse", R.string.settings_appearance_launcher_icon_eclipse),
    SUNRISE("Sunrise", R.string.settings_appearance_launcher_icon_sunrise),
    DAWN("Dawn", R.string.settings_appearance_launcher_icon_dawn),
    ;

    // The class name uses the namespace, the package name may have a suffix (debug builds)
    fun component(context: Context) = ComponentName(context.packageName, "org.breezyweather.launcher.$alias")
}

object LauncherIconHelper {

    fun getCurrent(context: Context): LauncherIcon {
        // Until the user picks one, all aliases are in the default state and the manifest enables Daybreak
        return LauncherIcon.entries.firstOrNull {
            context.packageManager.getComponentEnabledSetting(it.component(context)) ==
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } ?: LauncherIcon.DAYBREAK
    }

    fun getDrawable(context: Context, icon: LauncherIcon): Drawable {
        val packageManager = context.packageManager
        return packageManager
            .getActivityInfo(icon.component(context), PackageManager.MATCH_DISABLED_COMPONENTS)
            .loadIcon(packageManager)
    }

    fun setCurrent(context: Context, icon: LauncherIcon) {
        // The chosen one comes first, so that there is never a moment without a launcher entry
        val states = LauncherIcon.entries
            .sortedBy { it != icon }
            .map {
                it.component(context) to if (it == icon) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                }
            }
        val packageManager = context.packageManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.setComponentEnabledSettings(
                states.map { (component, state) ->
                    PackageManager.ComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
                }
            )
        } else {
            states.forEach { (component, state) ->
                packageManager.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
            }
        }
    }
}
