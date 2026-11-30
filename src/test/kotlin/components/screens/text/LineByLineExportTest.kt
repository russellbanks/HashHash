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

package components.screens.text

import com.appmattus.crypto.Algorithm
import kotlin.test.Test
import kotlin.test.assertEquals

class LineByLineExportTest {
    private val md5OfAbc = "900150983cd24fb0d6963f7d28e17f72"
    private val md5OfHello = "5d41402abc4b2a76b9719d911017c592"

    private fun rows(
        vararg lines: String,
        includeSourceText: Boolean = true,
        ignoreEmptyLines: Boolean = true,
        uppercase: Boolean = false
    ) = lineByLineRows(
        lines = lines.asSequence(),
        algorithm = Algorithm.MD5,
        includeSourceText = includeSourceText,
        ignoreEmptyLines = ignoreEmptyLines,
        uppercase = uppercase
    ).toList()

    @Test
    fun `rows contain only the hash when source text is excluded`() {
        assertEquals(
            listOf(listOf("Hash"), listOf(md5OfAbc), listOf(md5OfHello)),
            rows("abc", "hello", includeSourceText = false)
        )
    }

    @Test
    fun `rows contain the source text and its hash when source text is included`() {
        assertEquals(
            listOf(listOf("Text", "MD5 hash"), listOf("abc", md5OfAbc)),
            rows("abc", includeSourceText = true)
        )
    }

    @Test
    fun `hashes are uppercased when uppercase is selected without source text`() {
        assertEquals(
            listOf(listOf("Hash"), listOf(md5OfAbc.uppercase())),
            rows("abc", includeSourceText = false, uppercase = true)
        )
    }

    @Test
    fun `empty lines are skipped when ignoring empty lines`() {
        assertEquals(
            listOf(listOf("Text", "MD5 hash"), listOf("abc", md5OfAbc)),
            rows("", "abc", "", ignoreEmptyLines = true)
        )
    }
}
