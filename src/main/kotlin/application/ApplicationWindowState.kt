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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mayakapps.compose.windowstyler.WindowCornerPreference
import preferences.AppPreferences
import preferences.titlebar.TitleBar

class ApplicationWindowState(
    val models: WindowModels,
    private val openNewWindow: (WindowModels) -> Unit,
    private val close: (ApplicationWindowState) -> Unit,
    /** The title bar this window was opened with. */
    private val titleBar: TitleBar = AppPreferences.titleBar.value,
    /** The window corners this window was opened with. */
    private val windowCorner: WindowCornerPreference = AppPreferences.windowCorner.value
) {
    val titlePaneConfiguration = titleBar.toAuroraTitlePane()

    var needsRestarting by mutableStateOf(false)

    fun checkWindowNeedsRestarting(): Boolean {
        val titleBarChanged = titleBar != AppPreferences.titleBar.value
        val windowCornerChanged = windowCorner != AppPreferences.windowCorner.value
        needsRestarting = titleBarChanged || windowCornerChanged
        return needsRestarting
    }

    /**
     * Replaces this window with a new one, which keeps this window's [models] so nothing the user entered is lost.
     */
    fun restart() {
        openNewWindow(models)
        close()
    }

    private fun close() = close(this)
}
