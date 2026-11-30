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

import com.russellbanks.HashHash.BuildConfig
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.kohsuke.github.GitHub

@OptIn(ExperimentalTime::class)
object GitHubImpl {
    private val gitHub = GitHub.connectAnonymously()

    private val updateChecker = UpdateChecker(currentVersion = BuildConfig.appVersion) {
        withContext(Dispatchers.IO) {
            gitHub.getRepository(GitHubConstants.HashHash.Repository.FULL_NAME).latestRelease?.let {
                Release(tagName = it.tagName, htmlUrl = it.htmlUrl?.toURI())
            }
        }
    }

    val checkingGitHubAPI get() = updateChecker.isChecking
    val lastChecked get() = updateChecker.lastChecked
    val isUpdateAvailable get() = updateChecker.isUpdateAvailable
    val latestRelease get() = updateChecker.latestRelease

    val releasedVersionName get() = latestRelease?.tagName?.replace("v", "")

    val updateResponseText get() = when {
        checkingGitHubAPI -> "Checking"
        !isUpdateAvailable -> "You have the latest version"
        isUpdateAvailable -> "Out of date. Latest version is ${latestRelease?.tagName?.removePrefix("v")}"
        else -> "Error accessing GitHub API"
    }

    init {
        updateChecker.checkInBackground(CoroutineScope(Dispatchers.IO))
    }

    suspend fun checkForHashHashUpdate() = updateChecker.check()
}
