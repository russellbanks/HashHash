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
import kotlin.io.path.createTempFile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking

class FileHashStateTest {
    private val md5OfAbc = "900150983cd24fb0d6963f7d28e17f72"
    private val sha256OfAbc = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"

    private fun stateWithAbcFile() = FileHashState().apply {
        select(createTempFile().toFile().apply {
            writeText("abc")
            deleteOnExit()
        })
    }

    @Test
    fun `hashing stores an uppercase hash and completes progress`() = runBlocking {
        val state = stateWithAbcFile()

        state.hash(Algorithm.MD5)

        assertEquals(md5OfAbc.uppercase(), state.result(Algorithm.MD5))
        assertEquals(1f, state.progress)
    }

    @Test
    fun `hashing with no file selected stores an empty result`() = runBlocking {
        val state = FileHashState()

        state.hash(Algorithm.MD5)

        assertEquals("", state.result(Algorithm.MD5))
    }

    @Test
    fun `toggling case re-cases the stored hash`() = runBlocking {
        val state = stateWithAbcFile()
        state.hash(Algorithm.MD5)

        state.toggleCase()

        assertEquals(md5OfAbc, state.result(Algorithm.MD5))
    }

    @Test
    fun `toggling case applies to the hashes of every algorithm`() = runBlocking {
        val state = stateWithAbcFile()
        state.hash(Algorithm.MD5)
        state.hash(Algorithm.SHA_256)

        state.toggleCase()

        assertEquals(sha256OfAbc, state.result(Algorithm.SHA_256))
    }

    @Test
    fun `hashing after toggling case uses the selected case`() = runBlocking {
        val state = stateWithAbcFile()
        state.toggleCase()

        state.hash(Algorithm.MD5)

        assertEquals(md5OfAbc, state.result(Algorithm.MD5))
    }

    @Test
    fun `selecting a file discards stored hashes`() = runBlocking {
        val state = stateWithAbcFile()
        state.hash(Algorithm.MD5)

        state.select(null)

        assertNull(state.result(Algorithm.MD5))
    }
}
