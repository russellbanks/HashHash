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
package helper

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ThrottledProgressTest {
    private val reported = mutableListOf<Float>()

    @Test
    fun `reports at most once per step`() {
        val progress = ThrottledProgress(totalBytes = 1_000_000, step = 0.01f, onProgress = reported::add)

        repeat(1_000_000) { progress.advance(1) }

        assertTrue(reported.size <= 100, "reported ${reported.size} times")
    }

    @Test
    fun `completing always reports 100 percent`() {
        val progress = ThrottledProgress(totalBytes = 1_000, step = 0.5f, onProgress = reported::add)
        progress.advance(400)

        progress.complete()

        assertEquals(listOf(1f), reported)
    }

    @Test
    fun `progress never exceeds 100 percent if the file grows while being read`() {
        val progress = ThrottledProgress(totalBytes = 10, step = 0.01f, onProgress = reported::add)

        progress.advance(20)

        assertEquals(listOf(1f), reported)
    }
}
