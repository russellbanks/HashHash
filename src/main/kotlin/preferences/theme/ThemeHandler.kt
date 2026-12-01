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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jthemedetecor.OsThemeDetector
import io.klogging.Klogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.pushingpixels.aurora.theming.AuroraSkinDefinition
import org.pushingpixels.aurora.theming.geminiSkin
import org.pushingpixels.aurora.theming.nightShadeSkin
import java.util.prefs.Preferences

object ThemeHandler : Klogging {
    private const val THEME_KEY = "theme"

    private val preferences = Preferences.userNodeForPackage(javaClass)

    private var cachedTheme: Theme? = null

    private val osThemeDetector = OsThemeDetector.getDetector()

    var auroraSkin by mutableStateOf(theme.toAuroraTheme())

    var isDarkTheme by mutableStateOf(theme.isDark(osThemeDetector.isDark))
        private set

    var theme: Theme
        get() = cachedTheme ?: when (preferences.getInt(THEME_KEY, Theme.System.ordinal)) {
            Theme.Light.ordinal -> Theme.Light
            Theme.Dark.ordinal -> Theme.Dark
            else -> Theme.System
        }.also { cachedTheme = it }
        set(value) {
            preferences.putInt(THEME_KEY, value.ordinal)
            cachedTheme = value
            auroraSkin = value.toAuroraTheme()
            isDarkTheme = value.isDark(osThemeDetector.isDark)
            CoroutineScope(Dispatchers.Default).launch {
                logger.info {
                    "Put ${value.name} into preferences with the key of \"$THEME_KEY\" and the value of ${value.ordinal}"
                }
            }
        }

    init {
        osThemeDetector.registerListener {
            theme.also {
                if (it == Theme.System) {
                    auroraSkin = it.toAuroraTheme()
                    isDarkTheme = it.isDark(osThemeDetector.isDark)
                }
            }
        }
    }

    private fun Theme.toAuroraTheme(): AuroraSkinDefinition =
        if (isDark(osThemeDetector.isDark)) nightShadeSkin() else geminiSkin()
}
