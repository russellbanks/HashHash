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
import cafe.adriel.voyager.navigator.tab.Tab
import components.screens.compare.CompareFilesTab
import components.screens.file.FileTab
import components.screens.text.TextTab

/**
 * A main screen of the window, shown as a tab.
 */
interface HashHashTab : Tab {
    /**
     * The status text shown in the footer while this tab is selected.
     */
    fun footerText(models: WindowModels): String
}

/**
 * The window's tabs, in the order they are displayed.
 */
val hashHashTabs: List<HashHashTab> = listOf(FileTab, TextTab, CompareFilesTab)
