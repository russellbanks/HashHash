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

package components

import kotlin.test.Test
import kotlin.test.assertEquals

class TimerTest {
    @Test
    fun `seconds below a minute are kept as they are`() {
        assertEquals(Timer(minutes = 0, seconds = 42), Timer.fromElapsedSeconds(42))
    }

    @Test
    fun `seconds wrap around once a minute has passed`() {
        assertEquals(Timer(minutes = 1, seconds = 15), Timer.fromElapsedSeconds(75))
    }

    @Test
    fun `whole hours show as minutes with zero seconds`() {
        assertEquals(Timer(minutes = 60, seconds = 0), Timer.fromElapsedSeconds(3_600))
    }
}
