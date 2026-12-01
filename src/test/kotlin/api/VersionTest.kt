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

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VersionTest {
    @Test
    fun `same version is not newer`() {
        assertFalse(isNewerVersion(releaseTag = "v1.13.0", currentVersion = "1.13.0"))
    }

    @Test
    fun `release whose version contains the current version as a substring is newer`() {
        assertTrue(isNewerVersion(releaseTag = "v1.13.0", currentVersion = "1.1"))
    }

    @Test
    fun `older release is not newer`() {
        assertFalse(isNewerVersion(releaseTag = "v1.12.0", currentVersion = "1.13.0"))
    }

    @Test
    fun `components are compared numerically rather than alphabetically`() {
        assertTrue(isNewerVersion(releaseTag = "v1.10.0", currentVersion = "1.9.0"))
    }

    @Test
    fun `higher major version is newer`() {
        assertTrue(isNewerVersion(releaseTag = "v2.0.0", currentVersion = "1.13.0"))
    }

    @Test
    fun `missing trailing components count as zero`() {
        assertFalse(isNewerVersion(releaseTag = "v1.13", currentVersion = "1.13.0"))
    }

    @Test
    fun `unparseable release tag is not treated as newer`() {
        assertFalse(isNewerVersion(releaseTag = "nightly", currentVersion = "1.13.0"))
    }
}
