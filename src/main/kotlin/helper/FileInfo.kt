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

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.awt.AlphaComposite
import java.awt.image.BufferedImage
import java.io.File
import java.io.IOException
import java.nio.file.Files
import javax.imageio.ImageIO
import javax.swing.Icon
import javax.swing.filechooser.FileSystemView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val SystemIconSize = 64

/**
 * What the File and Compare screens show about a selected file.
 */
data class FileInfo(
    val type: String?,
    val extension: String,
    val size: String,
    val path: String,
    val preview: FilePreview
) {
    /**
     * The file's MIME type, or blank if it couldn't be determined.
     */
    val typeText: String get() = type.orEmpty()
}

/**
 * The picture shown for a selected file.
 */
sealed interface FilePreview {
    /**
     * The file is an image, so it is shown itself.
     */
    data class Image(val path: String) : FilePreview

    /**
     * The icon the operating system uses for the file.
     */
    class SystemIcon(val bitmap: ImageBitmap) : FilePreview

    /**
     * The app's generic file icon, used when there is no better preview.
     */
    data object Default : FilePreview
}

/**
 * Reads [file]'s details and preview on the IO dispatcher, because probing the file and loading its icon block.
 */
suspend fun loadFileInfo(file: File): FileInfo = withContext(Dispatchers.IO) {
    FileInfo(
        type = Files.probeContentType(file.toPath()),
        extension = file.extension,
        size = FileUtils.getFormattedBytes(file.length()),
        path = file.absolutePath,
        preview = preview(file)
    )
}

private fun preview(file: File): FilePreview = if (file.isImage()) {
    FilePreview.Image(file.path)
} else {
    systemIcon(file)?.let(FilePreview::SystemIcon) ?: FilePreview.Default
}

/**
 * Checks whether an image reader recognises the file's header, without decoding the whole image.
 */
private fun File.isImage(): Boolean = try {
    ImageIO.createImageInputStream(this)?.use { ImageIO.getImageReaders(it).hasNext() } == true
} catch (_: IOException) {
    false
}

private fun systemIcon(file: File): ImageBitmap? = FileSystemView.getFileSystemView()
    .getSystemIcon(file, SystemIconSize, SystemIconSize)
    ?.toBufferedImage()
    ?.toComposeImageBitmap()

private fun Icon.toBufferedImage(): BufferedImage {
    return BufferedImage(iconWidth, iconHeight, BufferedImage.TYPE_INT_ARGB).apply {
        createGraphics().apply {
            composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER)
            paintIcon(null, this, 0, 0)
            dispose()
        }
    }
}
