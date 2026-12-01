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

import kotlin.time.Duration.Companion.seconds

data class Timer(val minutes: Long, val seconds: Long) {
    companion object {
        private const val SECONDS_PER_MINUTE = 60

        fun fromElapsedSeconds(elapsedSeconds: Long): Timer {
            val elapsed = elapsedSeconds.seconds
            return Timer(minutes = elapsed.inWholeMinutes, seconds = elapsed.inWholeSeconds % SECONDS_PER_MINUTE)
        }
    }
}
