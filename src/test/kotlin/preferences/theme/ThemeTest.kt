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

package preferences.theme

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ThemeTest {
    @Test
    fun `light theme is not dark even when the OS is dark`() {
        assertFalse(Theme.Light.isDark(isOsDark = true))
    }

    @Test
    fun `dark theme is dark even when the OS is light`() {
        assertTrue(Theme.Dark.isDark(isOsDark = false))
    }

    @Test
    fun `system theme is light when the OS is light`() {
        assertFalse(Theme.System.isDark(isOsDark = false))
    }

    @Test
    fun `system theme is dark when the OS is dark`() {
        assertTrue(Theme.System.isDark(isOsDark = true))
    }
}
