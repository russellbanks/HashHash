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

import com.appmattus.crypto.Algorithm
import kotlin.io.path.createTempFile
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

class WindowModelsTest {
    private val md5OfAbc = "900150983CD24FB0D6963F7D28E17F72"
    private val sha256OfAbc = "BA7816BF8F01CFEA414140DE5DAE2223B00361A396177A9CB410FF61F20015AD"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val window = WindowModels(scope)
    private val otherWindow = WindowModels(scope)

    @AfterTest
    fun cancelScope() {
        scope.cancel()
    }

    private suspend fun awaitTextHash(models: WindowModels, expected: String): String {
        withTimeoutOrNull(5.seconds) {
            while (models.text.givenTextHash != expected) delay(10.milliseconds)
        }
        return models.text.givenTextHash
    }

    @Test
    fun `typing in one window does not change another window's text`() = runBlocking {
        window.text.onTextChanged("abc")

        assertEquals(md5OfAbc, awaitTextHash(window, md5OfAbc))
        assertEquals("", otherWindow.text.givenText)
        assertEquals("", otherWindow.text.givenTextHash)
    }

    @Test
    fun `choosing a file in one window does not change another window's file`() {
        window.file.setComponentFile(createTempFile().toFile().apply { deleteOnExit() })

        assertNull(otherWindow.file.file)
    }

    @Test
    fun `selecting an algorithm re-hashes text in that window only`() = runBlocking {
        window.text.onTextChanged("abc")
        otherWindow.text.onTextChanged("abc")
        awaitTextHash(window, md5OfAbc)
        awaitTextHash(otherWindow, md5OfAbc)

        window.selectAlgorithm(Algorithm.SHA_256)

        assertEquals(sha256OfAbc, awaitTextHash(window, sha256OfAbc))
        assertEquals(Algorithm.MD5, otherWindow.algorithm)
        assertEquals(md5OfAbc, otherWindow.text.givenTextHash)
    }
}
