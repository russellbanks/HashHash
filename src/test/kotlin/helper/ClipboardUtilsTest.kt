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

import java.awt.datatransfer.Clipboard
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection
import java.awt.datatransfer.Transferable
import java.awt.datatransfer.UnsupportedFlavorException
import java.awt.image.BufferedImage
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ClipboardUtilsTest {
    private fun clipboardWith(contents: Transferable?) = Clipboard("test").apply {
        if (contents != null) setContents(contents, null)
    }

    private class ImageSelection : Transferable {
        override fun getTransferDataFlavors() = arrayOf(DataFlavor.imageFlavor)

        override fun isDataFlavorSupported(flavor: DataFlavor) = flavor == DataFlavor.imageFlavor

        override fun getTransferData(flavor: DataFlavor): Any {
            if (!isDataFlavorSupported(flavor)) throw UnsupportedFlavorException(flavor)
            return BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB)
        }
    }

    private class ExpiredTextSelection : Transferable {
        override fun getTransferDataFlavors() = arrayOf(DataFlavor.stringFlavor)

        override fun isDataFlavorSupported(flavor: DataFlavor) = flavor == DataFlavor.stringFlavor

        override fun getTransferData(flavor: DataFlavor): Any = throw IOException("data no longer available")
    }

    @Test
    fun `text is returned with whitespace removed`() {
        assertEquals("abc123", ClipboardUtils.pastedHash(clipboardWith(StringSelection(" ab c\n123\t"))))
    }

    @Test
    fun `clipboard holding only an image returns null`() {
        assertNull(ClipboardUtils.pastedHash(clipboardWith(ImageSelection())))
    }

    @Test
    fun `empty clipboard returns null`() {
        assertNull(ClipboardUtils.pastedHash(clipboardWith(null)))
    }

    @Test
    fun `text that is no longer available returns null`() {
        assertNull(ClipboardUtils.pastedHash(clipboardWith(ExpiredTextSelection())))
    }

    @Test
    fun `clipboard in use by another application returns null`() {
        val busyClipboard = object : Clipboard("busy") {
            override fun getData(flavor: DataFlavor): Any = throw IllegalStateException("clipboard unavailable")
        }

        assertNull(ClipboardUtils.pastedHash(busyClipboard))
    }
}
