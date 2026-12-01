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

package components.screens

import application.WindowModels
import components.screens.compare.CompareFilesTab
import components.screens.file.FileTab
import components.screens.text.TextTab
import kotlin.io.path.createTempFile
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class HashHashTabTest {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val models = WindowModels(scope).apply {
        // Put each screen in a state with a different, non-empty footer
        file.setComponentFile(createTempFile().toFile().apply { deleteOnExit() })
        compare.first.select(createTempFile().toFile().apply { deleteOnExit() })
    }

    @AfterTest
    fun cancelScope() {
        scope.cancel()
    }

    @Test
    fun `file tab shows the file screen's footer`() {
        assertEquals("No hash", FileTab.footerText(models))
    }

    @Test
    fun `compare tab shows the compare screen's footer`() {
        assertEquals("2nd file not selected", CompareFilesTab.footerText(models))
    }

    @Test
    fun `text tab shows the text screen's footer`() {
        assertEquals(models.text.footerText, TextTab.footerText(models))
    }

    @Test
    fun `tabs are listed in display order`() {
        assertEquals(listOf(FileTab, TextTab, CompareFilesTab), hashHashTabs)
    }
}
