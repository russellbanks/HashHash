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

import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Runs each submitted computation in [scope] and passes its result to [onResult], but only if no newer computation
 * has been submitted since. Results of superseded computations are discarded, so a slow older computation can never
 * overwrite the result of a newer one.
 */
class LatestOnly<T>(private val scope: CoroutineScope, private val onResult: (T) -> Unit) {
    private val latestRequest = AtomicLong()
    private val publishLock = Any()

    fun submit(compute: () -> T) {
        val request = latestRequest.incrementAndGet()
        scope.launch {
            val result = compute()
            synchronized(publishLock) {
                if (request == latestRequest.get()) onResult(result)
            }
        }
    }
}
