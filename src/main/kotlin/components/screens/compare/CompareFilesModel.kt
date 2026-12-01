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

import Hashing
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.appmattus.crypto.Algorithm
import com.hoc081098.flowext.interval
import components.screens.ParentComponent
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch

object CompareFilesModel : ScreenModel {
    val algorithm get() = ParentComponent.algorithm

    val first = FileHashState()
    val second = FileHashState()
    private val files = listOf(first, second)

    private var comparisonJobs: List<Deferred<Unit>>? by mutableStateOf(null)

    val isComparing get() = comparisonJobs?.any(Deferred<Unit>::isActive) == true

    val footerText: String get() {
        val firstResult = first.result(algorithm)
        val secondResult = second.result(algorithm)
        return when {
            first.file == null && second.file == null -> "No files selected"
            first.file == null -> "1st file not selected"
            second.file == null -> "2nd file not selected"
            firstResult?.isBlank() == true && secondResult?.isBlank() == true -> "No hashes"
            firstResult?.isBlank() == true && secondResult?.isNotBlank() == true -> "No hash for 1st file"
            firstResult?.isNotBlank() == true && secondResult?.isBlank() == true -> "No hash for 2nd file"
            else -> ""
        }
    }

    val doHashesMatch get() = first.result(algorithm).equals(second.result(algorithm), ignoreCase = true)

    fun areHashesNotBlank() = files.all { it.result(algorithm)?.isNotBlank() == true }

    fun onCalculateClicked() {
        if (!isComparing) {
            screenModelScope.launch(Dispatchers.Default) {
                val algorithm = algorithm
                val jobs = files.map { file ->
                    async(Dispatchers.IO) { Hashing.catchFileHashingExceptions { file.hash(algorithm) } }
                }
                comparisonJobs = jobs
                files.zip(jobs).forEach { (file, job) ->
                    launch {
                        interval(Duration.ZERO, 1.seconds)
                            .takeWhile { job.isActive }
                            .collect(file::updateTimer)
                    }
                }
                jobs.awaitAll()
                comparisonJobs = null
            }
        } else {
            comparisonJobs?.forEach(Deferred<Unit>::cancel)
            comparisonJobs = null
            files.forEach(FileHashState::resetProgress)
        }
    }

    fun onAlgorithmClick(algorithm: Algorithm) {
        files.forEach { it.recase(algorithm) }
    }
}
