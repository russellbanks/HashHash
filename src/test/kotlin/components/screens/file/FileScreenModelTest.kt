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

import application.WindowModels
import com.appmattus.crypto.Algorithm
import java.io.File
import kotlin.io.path.createTempFile
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking

class FileScreenModelTest {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val models = WindowModels(scope)
    private val model = models.file

    @AfterTest
    fun cancelScope() {
        scope.cancel()
    }

    private val md5OfHello = "5d41402abc4b2a76b9719d911017c592"

    private fun existingFile() = createTempFile().toFile().apply {
        writeText("hello")
        deleteOnExit()
    }

    private fun missingFile() = existingFile().let { File(it.parentFile, "${it.name}-missing") }

    private suspend fun hash(file: File) {
        model.setComponentFile(file)
        model.onCalculateClicked()
        model.fileHashJob?.join()
    }

    @Test
    fun `successful hash replaces the error from an earlier failed hash`() = runBlocking {
        hash(missingFile())
        val existingFile = existingFile()

        hash(existingFile)

        assertEquals("Done!", model.footerText)
    }

    @Test
    fun `choosing a new file clears the error from an earlier failed hash`() = runBlocking {
        hash(missingFile())

        model.setComponentFile(existingFile())

        assertEquals("No hash", model.footerText)
    }

    @Test
    fun `toggling case applies to hashes made with every algorithm`() = runBlocking {
        val file = existingFile()
        hash(file)
        models.selectAlgorithm(Algorithm.SHA_256)
        hash(file)

        model.switchHashCase()
        models.selectAlgorithm(Algorithm.MD5)

        assertEquals(md5OfHello, model.hash)
    }

    @Test
    fun `error without a message shows the exception type`() {
        assertEquals(
            "IllegalStateException",
            fileFooterText(exception = IllegalStateException(), isHashing = false, hasHash = false, hasFile = true)
        )
    }
}
