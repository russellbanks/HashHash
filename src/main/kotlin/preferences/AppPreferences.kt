/**

HashHash
Copyright (C) 2024 Russell Banks

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.

 */
package preferences

import com.mayakapps.compose.windowstyler.WindowCornerPreference
import java.util.prefs.Preferences
import preferences.mode.Mode
import preferences.theme.Theme
import preferences.titlebar.TitleBar

/**
 * The app's saved settings.
 *
 * Each is kept in the preferences node and under the key that earlier versions used, so existing settings carry
 * over. Each legacy order is the enum's order when settings were saved by ordinal, and must not change.
 */
object AppPreferences {
    val mode = enumPreference(
        node = node("mode"),
        key = "mode",
        default = Mode.SIMPLE,
        legacyOrder = listOf(Mode.SIMPLE, Mode.ADVANCED)
    )

    val theme = enumPreference(
        node = node("theme"),
        key = "theme",
        default = Theme.System,
        legacyOrder = listOf(Theme.Light, Theme.Dark, Theme.System)
    )

    val titleBar = enumPreference(
        node = node("titlebar"),
        key = "titleBar",
        default = TitleBar.Native,
        legacyOrder = listOf(TitleBar.Custom, TitleBar.Native)
    )

    val windowCorner = enumPreference(
        node = node("windowcorner"),
        key = "windowCorner",
        default = WindowCornerPreference.DEFAULT,
        legacyOrder = listOf(
            WindowCornerPreference.DEFAULT,
            WindowCornerPreference.NOT_ROUNDED,
            WindowCornerPreference.ROUNDED,
            WindowCornerPreference.SMALL_ROUNDED
        )
    )

    /**
     * The node each setting's handler class used to get from Preferences.userNodeForPackage.
     */
    private fun node(name: String): Preferences = Preferences.userRoot().node("/preferences/$name")
}
