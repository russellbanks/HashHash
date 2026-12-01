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

import java.awt.Toolkit
import java.awt.datatransfer.Clipboard
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.UnsupportedFlavorException
import java.io.IOException

object ClipboardUtils {
    /**
     * Returns the text on [clipboard] with all whitespace removed, ready to use as a comparison hash, or null if the
     * clipboard holds no text or cannot be read.
     */
    fun pastedHash(clipboard: Clipboard = Toolkit.getDefaultToolkit().systemClipboard): String? = try {
        (clipboard.getData(DataFlavor.stringFlavor) as? String)?.filterNot(Char::isWhitespace)
    } catch (_: UnsupportedFlavorException) {
        null
    } catch (_: IOException) {
        null
    } catch (_: IllegalStateException) {
        null
    }
}
