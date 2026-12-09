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

package helper

import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import kotlin.io.path.createTempFile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlinx.coroutines.runBlocking

class FileInfoTest {
    private fun tempFile(suffix: String) = createTempFile(suffix = suffix).toFile().apply { deleteOnExit() }

    @Test
    fun `loads the file's extension, size and path`() = runBlocking {
        val file = tempFile(".txt").apply { writeText("hello") }

        val info = loadFileInfo(file)

        assertEquals("txt", info.extension)
        assertEquals("5 B", info.size)
        assertEquals(file.absolutePath, info.path)
    }

    @Test
    fun `an image file is previewed as the image itself`() = runBlocking {
        val file = tempFile(".png")
        ImageIO.write(BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB), "png", file)

        assertEquals(FilePreview.Image(file.path), loadFileInfo(file).preview)
    }

    @Test
    fun `a file that is not an image is not previewed as one`() = runBlocking {
        val file = tempFile(".png").apply { writeText("not really a png") }

        assertNotEquals<FilePreview>(FilePreview.Image(file.path), loadFileInfo(file).preview)
    }

    private fun infoWithType(type: String?) =
        FileInfo(type = type, extension = "", size = "", path = "", preview = FilePreview.Default)

    @Test
    fun `an unknown type is shown as blank rather than null`() {
        assertEquals("", infoWithType(null).typeText)
    }

    @Test
    fun `a known type is shown as is`() {
        assertEquals("text/plain", infoWithType("text/plain").typeText)
    }
}
