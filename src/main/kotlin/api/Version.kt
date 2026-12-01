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

/**
 * Returns true if [releaseTag] (such as `v1.13.0`) is a newer version than [currentVersion] (such as `1.12.0`).
 *
 * Versions are compared numerically, component by component, with missing components treated as zero. Returns false
 * if either version cannot be parsed, so that a malformed tag never prompts an update.
 */
fun isNewerVersion(releaseTag: String, currentVersion: String): Boolean {
    val release = parseVersion(releaseTag)
    val current = parseVersion(currentVersion)
    if (release == null || current == null) return false
    val firstDifference = (0 until maxOf(release.size, current.size))
        .map { index -> release.getOrElse(index) { 0 } to current.getOrElse(index) { 0 } }
        .firstOrNull { (releaseComponent, currentComponent) -> releaseComponent != currentComponent }
    return firstDifference != null && firstDifference.first > firstDifference.second
}

private fun parseVersion(version: String): List<Int>? {
    val components = version.trim()
        .removePrefix("v")
        .substringBefore('-')
        .substringBefore('+')
        .split('.')
        .map(String::toIntOrNull)
    return if (null in components) null else components.filterNotNull()
}
