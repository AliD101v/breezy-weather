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

package org.breezyweather.ui.settings.preference.composables

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.breezyweather.R
import org.breezyweather.common.extensions.toBitmap
import org.breezyweather.common.utils.helpers.LauncherIcon
import org.breezyweather.common.utils.helpers.LauncherIconHelper
import org.breezyweather.ui.common.composables.AlertDialogNoPadding

@Composable
fun LauncherIconPreferenceView(
    @StringRes titleId: Int,
    isFirst: Boolean = false,
    isLast: Boolean = false,
) {
    val context = LocalContext.current
    var current by remember { mutableStateOf(LauncherIconHelper.getCurrent(context)) }
    var dialogOpen by rememberSaveable { mutableStateOf(false) }

    PreferenceViewWithCard(
        title = stringResource(titleId),
        summary = stringResource(current.nameId),
        isFirst = isFirst,
        isLast = isLast
    ) {
        dialogOpen = true
    }

    if (dialogOpen) {
        val icons = remember {
            LauncherIcon.entries.associateWith {
                LauncherIconHelper.getDrawable(context, it).toBitmap().asImageBitmap()
            }
        }
        AlertDialogNoPadding(
            onDismissRequest = { dialogOpen = false },
            confirmButton = {
                TextButton(onClick = { dialogOpen = false }) {
                    Text(
                        text = stringResource(R.string.action_close),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            },
            title = {
                Text(
                    text = stringResource(titleId),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    LauncherIcon.entries.forEach { icon ->
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(icon.nameId)) },
                            leadingContent = {
                                icons[icon]?.let {
                                    Image(it, contentDescription = null, modifier = Modifier.size(48.dp))
                                }
                            },
                            trailingContent = { RadioButton(selected = icon == current, onClick = null) },
                            modifier = Modifier.selectable(selected = icon == current, role = Role.RadioButton) {
                                if (icon != current) {
                                    LauncherIconHelper.setCurrent(context, icon)
                                    current = icon
                                }
                                dialogOpen = false
                            }
                        )
                        Spacer(
                            modifier = Modifier.height(
                                dimensionResource(R.dimen.material3_card_settings_small_separator)
                            )
                        )
                    }
                }
            }
        )
    }
}
