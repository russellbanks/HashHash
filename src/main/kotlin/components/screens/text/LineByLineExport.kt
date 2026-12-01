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

import Hashing.hash
import com.appmattus.crypto.Algorithm

/**
 * Builds the CSV rows (header first) for a line-by-line hash export.
 */
fun lineByLineRows(
    lines: Sequence<String>,
    algorithm: Algorithm,
    includeSourceText: Boolean,
    ignoreEmptyLines: Boolean,
    uppercase: Boolean
): Sequence<List<String>> = sequence {
    yield(if (includeSourceText) listOf("Text", "${algorithm.algorithmName} hash") else listOf("Hash"))
    lines
        .filterNot { ignoreEmptyLines && it.isEmpty() }
        .forEach { line ->
            val hash = line.hash(algorithm).let { if (uppercase) it.uppercase() else it.lowercase() }
            yield(if (includeSourceText) listOf(line, hash) else listOf(hash))
        }
}
