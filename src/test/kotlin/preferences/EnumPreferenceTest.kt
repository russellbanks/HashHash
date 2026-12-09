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
package preferences

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EnumPreferenceTest {
    private enum class Size { Small, Medium, Large }

    private val node = InMemoryPreferences()

    private fun preference(legacyOrder: List<Size> = listOf(Size.Small, Size.Medium, Size.Large)) =
        enumPreference(node, key = "size", default = Size.Medium, legacyOrder = legacyOrder)

    @Test
    fun `uses the default when nothing is saved, without saving it`() {
        assertEquals(Size.Medium, preference().value)
        assertNull(node.get("size", null))
    }

    @Test
    fun `saves a new value by name`() {
        preference().value = Size.Large

        assertEquals("Large", node.get("size", null))
    }

    @Test
    fun `reads a value saved by name`() {
        node.put("size", "Small")

        assertEquals(Size.Small, preference().value)
    }

    @Test
    fun `migrates a value saved by ordinal to its name`() {
        node.putInt("size", 2)

        assertEquals(Size.Large, preference().value)
        assertEquals("Large", node.get("size", null))
    }

    @Test
    fun `reads an ordinal by the legacy order, not the enum's current order`() {
        node.putInt("size", 0)

        assertEquals(Size.Large, preference(legacyOrder = listOf(Size.Large, Size.Small)).value)
    }

    @Test
    fun `falls back to the default for an unrecognised value`() {
        node.put("size", "Huge")

        assertEquals(Size.Medium, preference().value)
    }

    @Test
    fun `falls back to the default for an ordinal out of range`() {
        node.putInt("size", 7)

        assertEquals(Size.Medium, preference().value)
    }
}
