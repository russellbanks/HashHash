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

package application

import com.mayakapps.compose.windowstyler.WindowCornerPreference
import kotlin.test.Test
import kotlin.test.assertSame
import preferences.titlebar.TitleBar

class ApplicationWindowStateTest {
    @Test
    fun `restart hands this window's models to the new window`() {
        val models = WindowModels()
        var newWindowModels: WindowModels? = null
        var closedWindow: ApplicationWindowState? = null
        val window = ApplicationWindowState(
            models = models,
            openNewWindow = { newWindowModels = it },
            close = { closedWindow = it },
            // Passed in so the test doesn't read, and so migrate, the user's saved settings
            titleBar = TitleBar.Native,
            windowCorner = WindowCornerPreference.DEFAULT
        )

        window.restart()

        assertSame(models, newWindowModels)
        assertSame(window, closedWindow)
    }
}
