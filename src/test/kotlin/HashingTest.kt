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
import Hashing.hash
import com.appmattus.crypto.Algorithm
import kotlin.io.path.createTempFile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class HashingTest {
    private fun fileOfSize(bytes: Int) = createTempFile().toFile().apply {
        writeBytes(ByteArray(bytes))
        deleteOnExit()
    }

    private fun progressWhileHashing(bytes: Int): List<Float> = runBlocking {
        buildList { fileOfSize(bytes).hash(Algorithm.MD5) { add(it) } }
    }

    @Test
    fun `progress reaches 100 percent for an empty file`() {
        assertEquals(1f, progressWhileHashing(0).last())
    }

    @Test
    fun `progress reaches 100 percent when the size is a multiple of the read buffer`() {
        assertEquals(1f, progressWhileHashing(32_768).last())
    }

    @Test
    fun `cancelling stops hashing before the end of the file`() = runBlocking {
        val file = fileOfSize(10_000_000)
        val progress = mutableListOf<Float>()

        val job = launch(Dispatchers.Default) {
            file.hash(Algorithm.MD5) {
                progress.add(it)
                if (it > 0f) cancel()
            }
        }
        job.join()

        assertTrue(job.isCancelled)
        assertTrue(progress.last() < 1f, "hashing reached ${progress.last()}")
    }

    @Test
    fun `progress starts at zero and never goes backwards`() {
        val progress = progressWhileHashing(1_000_000)

        assertEquals(0f, progress.first())
        assertEquals(progress.sorted(), progress)
    }
}
