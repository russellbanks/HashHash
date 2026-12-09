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

package preferences.theme

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jthemedetecor.OsThemeDetector
import org.pushingpixels.aurora.theming.AuroraSkinDefinition
import org.pushingpixels.aurora.theming.geminiSkin
import org.pushingpixels.aurora.theming.nightShadeSkin
import preferences.AppPreferences

/**
 * Works out the window's skin from the saved theme and, for the System theme, the operating system's.
 */
object ThemeHandler {
    private val osThemeDetector = OsThemeDetector.getDetector()

    private var isOsDark by mutableStateOf(osThemeDetector.isDark)

    val isDarkTheme: Boolean get() = AppPreferences.theme.value.isDark(isOsDark)

    val auroraSkin: AuroraSkinDefinition by derivedStateOf { if (isDarkTheme) nightShadeSkin() else geminiSkin() }

    init {
        osThemeDetector.registerListener { isOsDark = it }
    }
}
