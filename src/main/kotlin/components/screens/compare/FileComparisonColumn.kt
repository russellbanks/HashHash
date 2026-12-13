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

package components.screens.compare

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.appmattus.crypto.Algorithm
import components.HashProgress
import components.OutputTextFieldRow
import helper.FileUtils
import helper.Icons
import java.nio.file.Files
import org.pushingpixels.aurora.component.model.Command
import org.pushingpixels.aurora.component.model.CommandButtonPresentationModel
import org.pushingpixels.aurora.component.model.LabelContentModel
import org.pushingpixels.aurora.component.projection.CommandButtonProjection
import org.pushingpixels.aurora.component.projection.HorizontalSeparatorProjection
import org.pushingpixels.aurora.component.projection.LabelProjection
import org.pushingpixels.aurora.theming.IconFilterStrategy

@Composable
fun FileComparisonColumn(state: FileHashState, algorithm: Algorithm, modifier: Modifier = Modifier) {
    val file = state.file
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        CommandButtonProjection(
            contentModel = Command(
                text = "Select file",
                icon = Icons.Utility.folderOpen(),
                action = { FileUtils.openFileDialogAndGetResult()?.let(state::select) }
            ),
            presentationModel = CommandButtonPresentationModel(
                iconEnabledFilterStrategy = IconFilterStrategy.ThemedFollowText,
                iconActiveFilterStrategy = IconFilterStrategy.ThemedFollowText,
                textStyle = TextStyle(textAlign = TextAlign.Center)
            )
        ).project()
        SelectionContainer {
            Column {
                Icons.SystemIcon(modifier = Modifier.size(60.dp), file = file)
                Spacer(Modifier.height(10.dp))
                LabelProjection(
                    contentModel = LabelContentModel(
                        text = "Type: ${if (file != null) Files.probeContentType(file.toPath()) else ""}"
                    )
                ).project()
                LabelProjection(
                    contentModel = LabelContentModel(text = "Extension: ${file?.extension.orEmpty()}")
                ).project()
                LabelProjection(
                    contentModel = LabelContentModel(
                        text = "Size: ${if (file != null) FileUtils.getFormattedBytes(file.length()) else ""}"
                    )
                ).project()
                LabelProjection(
                    contentModel = LabelContentModel(text = "Path: ${file?.absolutePath.orEmpty()}")
                ).project()
            }
        }
        HorizontalSeparatorProjection().project(Modifier.fillMaxWidth())
        OutputTextFieldRow(
            value = state.result(algorithm).orEmpty(),
            isValueUppercase = state.isUppercase,
            onCaseClick = { state.toggleCase(algorithm) }
        )
        HorizontalSeparatorProjection().project(Modifier.fillMaxWidth())
        HashProgress(fileHashProgress = state.progress, timer = state.timer)
    }
}
