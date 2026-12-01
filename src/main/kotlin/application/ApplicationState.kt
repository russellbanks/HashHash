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

import androidx.compose.runtime.mutableStateListOf
import org.pushingpixels.aurora.window.AuroraApplicationScope

object ApplicationState {
    val windows = mutableStateListOf<ApplicationWindowState>()

    init {
        windows += windowState()
    }

    private fun openNewWindow(models: WindowModels) {
        windows += windowState(models)
    }

    private fun windowState(models: WindowModels = WindowModels()) = ApplicationWindowState(
        models = models,
        openNewWindow = ::openNewWindow,
        close = windows::remove
    )

    fun exitApplication(auroraApplicationScope: AuroraApplicationScope) {
        auroraApplicationScope.exitApplication()
    }
}
