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

package components.screens.file

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import application.WindowModels
import components.screens.HashHashTab
import cafe.adriel.voyager.navigator.tab.TabOptions
import components.ComparisonTextFieldRow
import components.ElapsedTimeResults
import components.HashProgress
import components.OutputTextFieldRow
import application.LocalWindowModels
import helper.ClipboardUtils
import helper.fileDropTarget
import org.pushingpixels.aurora.component.model.LabelContentModel
import org.pushingpixels.aurora.component.model.LabelPresentationModel
import org.pushingpixels.aurora.component.projection.HorizontalSeparatorProjection
import org.pushingpixels.aurora.component.projection.LabelProjection
import org.pushingpixels.aurora.theming.AuroraSkin
import kotlin.time.ExperimentalTime

object FileTab : HashHashTab {
    override fun footerText(models: WindowModels) = models.file.footerText

    private fun readResolve(): Any = FileTab

    override val options: TabOptions
        @Composable
        get() = remember {
            TabOptions(
                index = 0u,
                title = "File",
            )
        }

    @OptIn(ExperimentalTime::class)
    @Composable
    override fun Content() {
        val models = LocalWindowModels.current
        val model = models.file
        val backgroundColorTokens = AuroraSkin.colors.getNeutralContainerTokens(
            decorationAreaType = AuroraSkin.decorationAreaType
        )
        Column(
            modifier = Modifier
                .padding(16.dp)
                .border(1.dp, Color.Gray, RoundedCornerShape(6.dp))
                .padding(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 16.dp)
                .fileDropTarget(model::setComponentFile),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SelectFileRow(model::selectFile)
            FileInfoRow(model.file)
            HashButton(model.file, model.fileHashJob) { model.onCalculateClicked() }
            HorizontalSeparatorProjection().project(Modifier.fillMaxWidth())
            OutputTextFieldRow(
                value = model.resultMap.getOrDefault(models.algorithm, ""),
                isValueUppercase = model.hashedTextUppercase,
                onCaseClick = model::switchHashCase
            )
            HorizontalSeparatorProjection().project(Modifier.fillMaxWidth())
            ComparisonTextFieldRow(
                hashedOutput = model.resultMap.getOrDefault(models.algorithm, ""),
                comparisonHash = model.comparisonHash,
                onPasteClick = {
                    ClipboardUtils.pastedHash()?.let { model.comparisonHash = it }
                },
                onClearClick = { model.comparisonHash = "" },
                onTextFieldChange = { model.comparisonHash = it.filterNot(Char::isWhitespace) }
            )
            HorizontalSeparatorProjection().project(Modifier.fillMaxWidth())
            HashProgress(fileHashProgress = model.hashProgress, timer = model.timer)
            HorizontalSeparatorProjection().project(Modifier.fillMaxWidth())
            ElapsedTimeResults(
                instantBeforeHash = model.instantBeforeHash,
                instantAfterHash = model.instantAfterHash
            )
        }
        LabelProjection(
            contentModel = LabelContentModel(text = "Single file hashing"),
            presentationModel = LabelPresentationModel(textStyle = TextStyle(fontSize = 18.sp))
        ).project(
            Modifier.padding(horizontal = 32.dp, vertical = 3.dp).background(backgroundColorTokens.containerSurface)
        )
    }
}
