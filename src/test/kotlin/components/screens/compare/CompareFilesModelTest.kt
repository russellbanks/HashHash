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

import com.appmattus.crypto.Algorithm
import components.Timer
import components.screens.ParentComponent
import java.io.File
import kotlin.io.path.createTempFile
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeoutOrNull

@OptIn(ExperimentalCoroutinesApi::class)
class CompareFilesModelTest {
    private val originalAlgorithm = ParentComponent.algorithm

    @BeforeTest
    fun setUp() {
        // Voyager's screenModelScope is built on Dispatchers.Main, which has no platform implementation in unit tests
        Dispatchers.setMain(UnconfinedTestDispatcher())
        CompareFilesModel.first.select(null)
        CompareFilesModel.second.select(null)
    }

    @AfterTest
    fun restoreGlobalState() {
        // The model is a global object, so wait for this test's comparison to finish before the next test starts
        runBlocking { awaitUntil { !CompareFilesModel.isComparing } }
        Dispatchers.resetMain()
        ParentComponent.algorithm = originalAlgorithm
        CompareFilesModel.first.select(null)
        CompareFilesModel.second.select(null)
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
        CompareFilesModel.onCalculateClicked()
        awaitUntil { CompareFilesModel.areHashesNotBlank() }
        awaitUntil { !CompareFilesModel.isComparing }
    }

    @Test
    fun `footer asks for files when none are selected`() {
        assertEquals("No files selected", CompareFilesModel.footerText)
    }

    @Test
    fun `footer asks for the second file when only the first is selected`() {
        CompareFilesModel.first.select(tempFile("a"))

        assertEquals("2nd file not selected", CompareFilesModel.footerText)
    }

    @Test
    fun `footer asks for the first file when only the second is selected`() {
        CompareFilesModel.second.select(tempFile("a"))

        assertEquals("1st file not selected", CompareFilesModel.footerText)
    }

    @Test
    fun `files with the same content match`() = runBlocking {
        CompareFilesModel.first.select(tempFile("same"))
        CompareFilesModel.second.select(tempFile("same"))

        compare()

        assertTrue(CompareFilesModel.areHashesNotBlank())
        assertTrue(CompareFilesModel.doHashesMatch)
        assertEquals("", CompareFilesModel.footerText)
    }

    @Test
    fun `files with different content do not match`() = runBlocking {
        CompareFilesModel.first.select(tempFile("one"))
        CompareFilesModel.second.select(tempFile("two"))

        compare()

        assertTrue(CompareFilesModel.areHashesNotBlank())
        assertFalse(CompareFilesModel.doHashesMatch)
    }

    @Test
    fun `choosing a new file resets its progress and timer`() = runBlocking {
        CompareFilesModel.first.select(tempFile("same"))
        CompareFilesModel.second.select(tempFile("same"))
        compare()

        CompareFilesModel.first.select(tempFile("other"))

        assertEquals(0f, CompareFilesModel.first.progress)
        assertEquals(Timer(minutes = 0, seconds = 0), CompareFilesModel.first.timer)
    }

    @Test
    fun `choosing a new file discards the previous comparison`() = runBlocking {
        CompareFilesModel.first.select(tempFile("same"))
        CompareFilesModel.second.select(tempFile("same"))
        compare()

        CompareFilesModel.second.select(tempFile("other"))

        assertFalse(CompareFilesModel.areHashesNotBlank())
    }

    @Test
    fun `each file reports its own hash progress`() = runBlocking {
        val existingFile = tempFile("hello")
        val missingFile = File(existingFile.parentFile, "${existingFile.name}-missing")
        CompareFilesModel.first.select(missingFile)
        CompareFilesModel.second.select(existingFile)

        CompareFilesModel.onCalculateClicked()
        awaitUntil { CompareFilesModel.second.progress >= 1f }

        assertEquals(1f, CompareFilesModel.second.progress)
        assertEquals(0f, CompareFilesModel.first.progress)
    }

    @Test
    fun `uses the algorithm selected after the model was first loaded`() {
        ParentComponent.algorithm = Algorithm.MD5
        CompareFilesModel.algorithm // load the model while MD5 is selected

        ParentComponent.algorithm = Algorithm.SHA_256

        assertEquals(Algorithm.SHA_256, CompareFilesModel.algorithm)
    }
}
