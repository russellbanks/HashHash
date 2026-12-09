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

import application.WindowModels
import com.appmattus.crypto.Algorithm
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

class TextScreenModelTest {
    private val md5OfAbc = "900150983cd24fb0d6963f7d28e17f72"
    private val sha256OfAbc = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val models = WindowModels(scope)
    private val model = models.text

    @AfterTest
    fun cancelScope() {
        scope.cancel()
    }

    /** Waits for the hash to settle on [expected], then returns the hash so the caller can assert on it. */
    private suspend fun awaitHash(expected: String): String {
        withTimeoutOrNull(5.seconds) {
            while (model.givenTextHash != expected) delay(10.milliseconds)
        }
        return model.givenTextHash
    }

    @Test
    fun `hash follows the latest typed text`() = runBlocking {
        model.onTextChanged("a")
        model.onTextChanged("ab")
        model.onTextChanged("abc")

        assertEquals(md5OfAbc.uppercase(), awaitHash(md5OfAbc.uppercase()))
    }

    @Test
    fun `toggling case re-cases the hash`() = runBlocking {
        model.onTextChanged("abc")
        awaitHash(md5OfAbc.uppercase())

        model.toggleHashCase()

        assertEquals(md5OfAbc, awaitHash(md5OfAbc))
    }

    @Test
    fun `toggling case changes the hash straight away without re-hashing`() = runBlocking {
        model.onTextChanged("abc")
        awaitHash(md5OfAbc.uppercase())

        model.toggleHashCase()

        assertEquals(md5OfAbc, model.givenTextHash)
    }

    @Test
    fun `clearing text clears the hash`() = runBlocking {
        model.onTextChanged("abc")
        awaitHash(md5OfAbc.uppercase())

        model.clearText()

        assertEquals("", awaitHash(""))
        assertEquals("", model.givenText)
    }

    @Test
    fun `changing algorithm re-hashes with the new algorithm`() = runBlocking {
        model.onTextChanged("abc")
        awaitHash(md5OfAbc.uppercase())

        models.selectAlgorithm(Algorithm.SHA_256)

        assertEquals(sha256OfAbc.uppercase(), awaitHash(sha256OfAbc.uppercase()))
    }
}
