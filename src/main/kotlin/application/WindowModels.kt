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

import androidx.compose.material.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.appmattus.crypto.Algorithm
import components.screens.compare.CompareFilesModel
import components.screens.file.FileScreenModel
import components.screens.text.TextScreenModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * The state of one window: the selected algorithm, the snackbar and the model behind each screen.
 */
class WindowModels(scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)) {
    var algorithm: Algorithm by mutableStateOf(Algorithm.MD5)
        private set

    val snackbarHostState = SnackbarHostState()

    val file = FileScreenModel(scope) { algorithm }
    val text = TextScreenModel(scope) { algorithm }
    val compare = CompareFilesModel(scope) { algorithm }

    /**
     * Selects [algorithm] and re-hashes the text with it. The File and Compare screens look up their stored hash for
     * the selected algorithm when they're displayed, so they need no update.
     */
    fun selectAlgorithm(algorithm: Algorithm) {
        if (algorithm == this.algorithm) return
        this.algorithm = algorithm
        text.onAlgorithmClick(algorithm)
    }
}

val LocalWindowModels = staticCompositionLocalOf<WindowModels> { error("No WindowModels provided") }
