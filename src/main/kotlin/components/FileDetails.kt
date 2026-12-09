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

package components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import coil3.compose.AsyncImage
import helper.FileInfo
import helper.FilePreview
import helper.Icons
import helper.loadFileInfo
import java.io.File
import org.pushingpixels.aurora.component.model.LabelContentModel
import org.pushingpixels.aurora.component.projection.LabelProjection

/**
 * Loads [file]'s details in the background once per file. Gives null while loading or when no file is selected.
 */
@Composable
fun rememberFileInfo(file: File?): FileInfo? {
    val info by produceState<FileInfo?>(initialValue = null, file) {
        value = file?.let { loadFileInfo(it) }
    }
    return info
}

@Composable
fun FilePreviewImage(preview: FilePreview?, modifier: Modifier) {
    when (preview) {
        is FilePreview.Image -> AsyncImage(
            model = preview.path,
            contentDescription = null,
            modifier = modifier,
            error = Icons.file()
        )
        is FilePreview.SystemIcon -> Image(bitmap = preview.bitmap, contentDescription = null, modifier = modifier)
        FilePreview.Default, null -> Icons.FileImage(modifier)
    }
}

@Composable
fun FileDetailLabels(info: FileInfo?) {
    listOf(
        "Type" to info?.typeText,
        "Extension" to info?.extension,
        "Size" to info?.size,
        "Path" to info?.path
    ).forEach { (label, value) ->
        LabelProjection(contentModel = LabelContentModel(text = "$label: ${value.orEmpty()}")).project()
    }
}
