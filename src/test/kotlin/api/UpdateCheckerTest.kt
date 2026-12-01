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

package api

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateCheckerTest {
    private val newerRelease = Release(tagName = "v2.0.0", htmlUrl = null)
    private val currentRelease = Release(tagName = "v1.0.0", htmlUrl = null)

    private fun checker(fetchLatestRelease: suspend () -> Release?) =
        UpdateChecker(currentVersion = "1.0.0", fetchLatestRelease = fetchLatestRelease)

    @Test
    fun `background check reports an update once the newer release has been fetched`() = runTest {
        val checker = checker { newerRelease }

        checker.checkInBackground(this)
        advanceUntilIdle()

        assertTrue(checker.isUpdateAvailable)
    }

    @Test
    fun `check reports an update when a newer release exists`() = runTest {
        val checker = checker { newerRelease }

        checker.check()

        assertTrue(checker.isUpdateAvailable)
    }

    @Test
    fun `check reports no update when the latest release is the current version`() = runTest {
        val checker = checker { currentRelease }

        checker.check()

        assertFalse(checker.isUpdateAvailable)
    }

    @Test
    fun `check reports checking only while the fetch is in progress`() = runTest {
        val fetched = CompletableDeferred<Release?>()
        val checker = checker { fetched.await() }

        launch { checker.check() }
        runCurrent()
        assertTrue(checker.isChecking)

        fetched.complete(newerRelease)
        advanceUntilIdle()
        assertFalse(checker.isChecking)
    }

    @Test
    fun `failed fetch reports no update and stops checking`() = runTest {
        val checker = checker { throw IOException("offline") }

        checker.check()

        assertFalse(checker.isUpdateAvailable)
        assertFalse(checker.isChecking)
    }
}
