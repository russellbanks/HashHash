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

package components.screens.compare

import Hashing.hash
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.appmattus.crypto.Algorithm
import components.Timer
import helper.withCase
import java.io.File

/**
 * The selected file, its hashes and the progress of hashing it, for one side of the Compare screen.
 */
class FileHashState {
    var file: File? by mutableStateOf(null)
        private set

    var isUppercase by mutableStateOf(true)
        private set

    var progress by mutableStateOf(0F)
        private set

    var timer by mutableStateOf(Timer(minutes = 0, seconds = 0))
        private set

    /**
     * Each algorithm's hash as the hasher returned it. The selected case is only applied when it is read.
     */
    private val results = mutableStateMapOf<Algorithm, String>()

    /**
     * The [algorithm] hash in the selected case, or null if the file hasn't been hashed with it.
     */
    fun result(algorithm: Algorithm): String? = results[algorithm]?.withCase(isUppercase)

    /**
     * Selects [file], discarding the previous file's hashes, progress and timer.
     */
    fun select(file: File?) {
        results.clear()
        progress = 0F
        timer = Timer(minutes = 0, seconds = 0)
        this.file = file
    }

    /**
     * Hashes the selected file with [algorithm], storing an empty result if no file is selected.
     */
    suspend fun hash(algorithm: Algorithm) {
        results[algorithm] = file?.hash(algorithm) { progress = it }.orEmpty()
    }

    fun updateTimer(elapsedSeconds: Long) {
        timer = Timer.fromElapsedSeconds(elapsedSeconds)
    }

    fun resetProgress() {
        progress = 0F
    }

    fun toggleCase() {
        isUppercase = !isUppercase
    }
}
