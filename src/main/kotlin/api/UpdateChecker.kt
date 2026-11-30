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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.klogging.Klogging
import java.io.IOException
import java.net.URI
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

data class Release(val tagName: String, val htmlUrl: URI?)

@OptIn(ExperimentalTime::class)
class UpdateChecker(
    private val currentVersion: String,
    private val fetchLatestRelease: suspend () -> Release?
) : Klogging {
    var isChecking by mutableStateOf(false)
        private set

    var lastChecked: Instant? by mutableStateOf(null)
        private set

    var latestRelease: Release? by mutableStateOf(null)
        private set

    val isUpdateAvailable
        get() = latestRelease?.tagName?.let { isNewerVersion(it, currentVersion) } == true

    fun checkInBackground(scope: CoroutineScope) {
        scope.launch { check() }
    }

    suspend fun check() {
        if (!isChecking) {
            isChecking = true
            try {
                latestRelease = fetchLatestRelease()
            } catch (ioException: IOException) {
                logger.warn(ioException)
            }
            lastChecked = Clock.System.now()
            isChecking = false
        }
    }
}
