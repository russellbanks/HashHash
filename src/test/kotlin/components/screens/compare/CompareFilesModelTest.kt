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
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CompareFilesModelTest {
    private val originalAlgorithm = ParentComponent.algorithm

    @AfterTest
    fun restoreSelectedAlgorithm() {
        ParentComponent.algorithm = originalAlgorithm
    }

    @Test
    fun `uses the algorithm selected after the model was first loaded`() {
        ParentComponent.algorithm = Algorithm.MD5
        CompareFilesModel.algorithm // load the model while MD5 is selected

        ParentComponent.algorithm = Algorithm.SHA_256

        assertEquals(Algorithm.SHA_256, CompareFilesModel.algorithm)
    }
}
