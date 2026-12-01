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

import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking

class LatestOnlyTest {
    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.Default + job)

    @Volatile
    private var published: String? = null
    private val newPublished = CountDownLatch(1)

    private val latestOnly = LatestOnly<String>(scope) { result ->
        published = result
        if (result == "new") newPublished.countDown()
    }

    @AfterTest
    fun cancelScope() {
        scope.cancel()
    }

    @Test
    fun `result of an older request that finishes last does not replace the newest result`() = runBlocking {
        val oldStarted = CountDownLatch(1)
        val releaseOld = CountDownLatch(1)
        latestOnly.submit {
            oldStarted.countDown()
            releaseOld.await()
            "old"
        }
        assertTrue(oldStarted.await(5, TimeUnit.SECONDS))

        latestOnly.submit { "new" }
        assertTrue(newPublished.await(5, TimeUnit.SECONDS))
        releaseOld.countDown()
        job.children.toList().joinAll()

        assertEquals("new", published)
    }

    @Test
    fun `result of the only request is published`() = runBlocking {
        latestOnly.submit { "new" }
        job.children.toList().joinAll()

        assertEquals("new", published)
    }
}
