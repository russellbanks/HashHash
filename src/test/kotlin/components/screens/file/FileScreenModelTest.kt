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

package components.screens.file

import java.io.File
import kotlin.io.path.createTempFile
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class FileScreenModelTest {
    @BeforeTest
    fun setMainDispatcher() {
        // Voyager's screenModelScope is built on Dispatchers.Main, which has no platform implementation in unit tests
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    private fun existingFile() = createTempFile().toFile().apply {
        writeText("hello")
        deleteOnExit()
    }

    private fun missingFile() = existingFile().let { File(it.parentFile, "${it.name}-missing") }

    private suspend fun hash(file: File) {
        FileScreenModel.setComponentFile(file)
        FileScreenModel.onCalculateClicked()
        FileScreenModel.fileHashJob?.join()
    }

    @Test
    fun `successful hash replaces the error from an earlier failed hash`() = runBlocking {
        hash(missingFile())
        val existingFile = existingFile()

        hash(existingFile)

        assertEquals("Done!", FileScreenModel.footerText)
    }

    @Test
    fun `choosing a new file clears the error from an earlier failed hash`() = runBlocking {
        hash(missingFile())

        FileScreenModel.setComponentFile(existingFile())

        assertEquals("No hash", FileScreenModel.footerText)
    }

    @Test
    fun `error without a message shows the exception type`() {
        assertEquals(
            "IllegalStateException",
            fileFooterText(exception = IllegalStateException(), isHashing = false, hasHash = false, hasFile = true)
        )
    }
}
