package io.legado.app.ui.book.read.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import io.legado.app.R
import io.legado.app.help.DefaultData
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.widget.components.alert.AppAlertDialog
import io.legado.app.ui.widget.components.checkBox.AppCheckbox
import io.legado.app.ui.widget.components.text.AppText

/**
 * 阅读主题「从预设添加」：勾选多套配色预设，确定后每套各建一个新主题。
 * 色点与「恢复」预设弹窗同款：背景色 + 文字色；背景是图片的预设，背景色点回落成浅灰。
 */
@Composable
fun ReadColorPresetPickerDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: (presetIndices: List<Int>) -> Unit,
) {
    val presets = DefaultData.readColorPresets
    val selected = remember { mutableStateListOf<Int>() }
    LaunchedEffect(show) { if (show) selected.clear() }

    AppAlertDialog(
        show = show,
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.theme_list_add_from_presets),
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                presets.forEachIndexed { index, preset ->
                    val checked = index in selected
                    val toggle = { if (checked) selected.remove(index) else selected.add(index) }
                    val bgColor = runCatching { preset.bgStr.toColorInt() }.getOrDefault(0xFFEEEEEE.toInt())
                    val textColor = runCatching { preset.curTextColor() }.getOrDefault(0xFF000000.toInt())
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { toggle() }
                            .padding(vertical = 4.dp),
                    ) {
                        AppCheckbox(checked = checked, onCheckedChange = { toggle() })
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.size(20.dp).clip(CircleShape).background(Color(bgColor)))
                        Spacer(Modifier.width(6.dp))
                        Box(Modifier.size(20.dp).clip(CircleShape).background(Color(textColor)))
                        Spacer(Modifier.width(12.dp))
                        AppText(
                            text = preset.name,
                            style = LegadoTheme.typography.labelMediumEmphasized,
                        )
                    }
                }
            }
        },
        confirmText = stringResource(R.string.theme_list_add_from_presets_confirm, selected.size),
        confirmEnabled = selected.isNotEmpty(),
        onConfirm = { onConfirm(selected.sorted()) },
        dismissText = stringResource(R.string.cancel),
        onDismiss = onDismissRequest,
    )
}
