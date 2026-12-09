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

package components.screens.text

import Hashing.hash
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.appmattus.crypto.Algorithm
import com.github.doyaaaaaken.kotlincsv.dsl.csvWriter
import helper.FileUtils
import helper.LatestOnly
import helper.withCase
import kotlinx.coroutines.CoroutineScope
import org.lwjgl.BufferUtils
import org.lwjgl.system.MemoryUtil

class TextScreenModel(scope: CoroutineScope, private val selectedAlgorithm: () -> Algorithm) {
    var givenText by mutableStateOf("")
    var comparisonHash by mutableStateOf("")
    var hashedTextUppercase by mutableStateOf(true)
        private set

    /**
     * The text's hash as the hasher returned it. The selected case is only applied in [givenTextHash].
     */
    private var rawHash by mutableStateOf("")

    /**
     * The text's hash in the selected case.
     */
    val givenTextHash: String get() = rawHash.withCase(hashedTextUppercase)

    private var exception: Exception? by mutableStateOf(null)

    var ignoreEmptyLines by mutableStateOf(true)
    var isTextLineByLineErrorVisible by mutableStateOf(false)
    var isTextLineByLineUppercase by mutableStateOf(true)
    var includeSourceText by mutableStateOf(true)
    var selectedDelimiter by mutableStateOf(Delimiter.NewLine)

    val footerText: String get() = if (exception != null) {
        "${selectedAlgorithm().algorithmName}: ${exception?.localizedMessage?.replaceFirstChar(Char::titlecaseChar)}"
    } else {
        ""
    }

    private val latestHash = LatestOnly<Result<String>>(scope) {
        it.onSuccess { hash -> rawHash = hash }
            .onFailure { throwable -> if (throwable is Exception) exception = throwable else throw throwable }
    }

    /**
     * Hashes the current text in the background. If the text or algorithm changes before the hash finishes, its result
     * is discarded in favour of the newer one.
     */
    fun hashGivenText(algorithm: Algorithm = selectedAlgorithm()) {
        val text = givenText
        latestHash.submit {
            runCatching { if (text.isEmpty()) "" else text.hash(algorithm) }
        }
    }

    fun onAlgorithmClick(algorithm: Algorithm) = hashGivenText(algorithm)

    fun onTextChanged(text: String) {
        givenText = text
        isTextLineByLineErrorVisible = false
        hashGivenText()
    }

    fun toggleHashCase() {
        hashedTextUppercase = !hashedTextUppercase
    }

    fun clearText() {
        givenText = ""
        hashGivenText()
    }

    suspend fun hashTextLineByLine(text: String) {
        hashTextLineByLine(text.splitToSequence(selectedDelimiter.delimiter))
    }

    private suspend fun hashTextLineByLine(lines: Sequence<String>) {
        FileUtils.openSaveFileDialog(
            title = "Save",
            defaultPathAndFile = null,
            filterPatterns = BufferUtils.createPointerBuffer(1).apply {
                put(MemoryUtil.memASCII("*.csv"))
                rewind()
            },
            singleFilterDescription = "Comma separated values (*.csv)"
        )?.let { path ->
            csvWriter().openAsync(path) {
                lineByLineRows(
                    lines = lines,
                    algorithm = selectedAlgorithm(),
                    includeSourceText = includeSourceText,
                    ignoreEmptyLines = ignoreEmptyLines,
                    uppercase = isTextLineByLineUppercase
                ).forEach { writeRow(it) }
            }
        }
    }

    suspend fun hashFileLineByLine() {
        FileUtils.openFileDialogAndGetResult()?.useLines { lines ->
            if (selectedDelimiter == Delimiter.NewLine) {
                hashTextLineByLine(lines)
            } else {
                hashTextLineByLine(
                    lines.joinToString(Delimiter.NewLine.delimiter).splitToSequence(selectedDelimiter.delimiter)
                )
            }
        }
    }

    fun characterCountAsString(): String {
        return "${"%,d".format(givenText.count())} character${if (givenText.count() != 1) "s" else ""}"
    }
}
