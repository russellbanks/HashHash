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

import application.WindowModels
import com.appmattus.crypto.Algorithm
import components.Timer
import java.io.File
import kotlin.io.path.createTempFile
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

class CompareFilesModelTest {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val models = WindowModels(scope)
    private val model = models.compare

    @AfterTest
    fun cancelScope() {
        scope.cancel()
    }

    private fun tempFile(content: String) = createTempFile().toFile().apply {
        writeText(content)
        deleteOnExit()
    }

    private suspend fun awaitUntil(condition: () -> Boolean) {
        withTimeoutOrNull(5.seconds) {
            while (!condition()) delay(10.milliseconds)
        }
    }

    /** Runs a comparison of two readable files and waits until it has fully finished. */
    private suspend fun compare() {
        model.onCalculateClicked()
        awaitUntil { model.areHashesNotBlank() }
        awaitUntil { !model.isComparing }
    }

    @Test
    fun `footer asks for files when none are selected`() {
        assertEquals("No files selected", model.footerText)
    }

    @Test
    fun `footer asks for the second file when only the first is selected`() {
        model.first.select(tempFile("a"))

        assertEquals("2nd file not selected", model.footerText)
    }

    @Test
    fun `footer asks for the first file when only the second is selected`() {
        model.second.select(tempFile("a"))

        assertEquals("1st file not selected", model.footerText)
    }

    @Test
    fun `files with the same content match`() = runBlocking {
        model.first.select(tempFile("same"))
        model.second.select(tempFile("same"))

        compare()

        assertTrue(model.areHashesNotBlank())
        assertTrue(model.doHashesMatch)
        assertEquals("", model.footerText)
    }

    @Test
    fun `files with different content do not match`() = runBlocking {
        model.first.select(tempFile("one"))
        model.second.select(tempFile("two"))

        compare()

        assertTrue(model.areHashesNotBlank())
        assertFalse(model.doHashesMatch)
    }

    @Test
    fun `choosing a new file resets its progress and timer`() = runBlocking {
        model.first.select(tempFile("same"))
        model.second.select(tempFile("same"))
        compare()

        model.first.select(tempFile("other"))

        assertEquals(0f, model.first.progress)
        assertEquals(Timer(minutes = 0, seconds = 0), model.first.timer)
    }

    @Test
    fun `choosing a new file discards the previous comparison`() = runBlocking {
        model.first.select(tempFile("same"))
        model.second.select(tempFile("same"))
        compare()

        model.second.select(tempFile("other"))

        assertFalse(model.areHashesNotBlank())
    }

    @Test
    fun `each file reports its own hash progress`() = runBlocking {
        val existingFile = tempFile("hello")
        val missingFile = File(existingFile.parentFile, "${existingFile.name}-missing")
        model.first.select(missingFile)
        model.second.select(existingFile)

        model.onCalculateClicked()
        awaitUntil { model.second.progress >= 1f }

        assertEquals(1f, model.second.progress)
        assertEquals(0f, model.first.progress)
    }

    @Test
    fun `uses the algorithm selected after the model was created`() {
        models.selectAlgorithm(Algorithm.SHA_256)

        assertEquals(Algorithm.SHA_256, model.algorithm)
    }
}
