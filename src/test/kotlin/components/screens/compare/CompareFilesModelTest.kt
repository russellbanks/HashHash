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

import com.appmattus.crypto.Algorithm
import components.screens.ParentComponent
import components.screens.compare.CompareFilesModel.FileComparison
import java.io.File
import kotlin.io.path.createTempFile
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeoutOrNull

@OptIn(ExperimentalCoroutinesApi::class)
class CompareFilesModelTest {
    private val originalAlgorithm = ParentComponent.algorithm

    @BeforeTest
    fun setMainDispatcher() {
        // Voyager's screenModelScope is built on Dispatchers.Main, which has no platform implementation in unit tests
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun restoreGlobalState() {
        Dispatchers.resetMain()
        ParentComponent.algorithm = originalAlgorithm
        CompareFilesModel.setDroppedFile(FileComparison.One, null)
        CompareFilesModel.setDroppedFile(FileComparison.Two, null)
    }

    @Test
    fun `each file reports its own hash progress`() = runBlocking {
        val existingFile = createTempFile().toFile().apply {
            writeText("hello")
            deleteOnExit()
        }
        val missingFile = File(existingFile.parentFile, "${existingFile.name}-missing")
        CompareFilesModel.setDroppedFile(FileComparison.One, missingFile)
        CompareFilesModel.setDroppedFile(FileComparison.Two, existingFile)

        CompareFilesModel.onCalculateClicked()
        withTimeoutOrNull(5.seconds) {
            while (CompareFilesModel.hashProgress(FileComparison.Two) < 1f) delay(10.milliseconds)
        }

        assertEquals(1f, CompareFilesModel.hashProgress(FileComparison.Two))
        assertEquals(0f, CompareFilesModel.hashProgress(FileComparison.One))
    }

    @Test
    fun `uses the algorithm selected after the model was first loaded`() {
        ParentComponent.algorithm = Algorithm.MD5
        CompareFilesModel.algorithm // load the model while MD5 is selected

        ParentComponent.algorithm = Algorithm.SHA_256

        assertEquals(Algorithm.SHA_256, CompareFilesModel.algorithm)
    }
}
