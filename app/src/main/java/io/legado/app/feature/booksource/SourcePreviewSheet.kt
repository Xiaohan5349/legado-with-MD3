package io.legado.app.feature.booksource

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.domain.model.SourceFailure
import io.legado.app.domain.model.SourcePreview
import io.legado.app.ui.widget.components.alert.AppAlertDialog
import io.legado.app.ui.widget.components.button.series.MediumPlainButton
import io.legado.app.ui.widget.components.progressIndicator.AppCircularProgressIndicator
import io.legado.app.ui.widget.components.text.AppText

@Stable
data class SourcePreviewUiState(
    val sourceUrl: String,
    val bookUrl: String,
    val isLoading: Boolean = true,
    val canLogin: Boolean = false,
    val preview: SourcePreview? = null,
    val failure: SourceFailure? = null,
)

@Composable
fun SourcePreviewSheet(
    state: SourcePreviewUiState?,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onLogin: () -> Unit,
    onSwitch: () -> Unit,
    confirmText: String = stringResource(R.string.replace_current_book),
) {
    val failure = state?.failure ?: state?.preview?.failure
    if (failure != null) {
        SourceFailureDialog(
            failure, onDismiss, onRetry,
            onLogin = onLogin.takeIf { state?.canLogin == true },
            onChangeSource = onDismiss,
        )
        return
    }
    AppAlertDialog(
        show = state != null,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.source_preview_title),
        confirmText = confirmText,
        confirmEnabled = state?.preview != null && !state.isLoading,
        onConfirm = onSwitch,
        dismissText = stringResource(R.string.close), onDismiss = onDismiss,
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (state?.isLoading == true) AppCircularProgressIndicator()
                state?.preview?.let { preview ->
                    if (preview.chapterTitle.isNotEmpty()) {
                        AppText(stringResource(R.string.source_preview_chapter, preview.chapterCount, preview.chapterTitle))
                        AppText(stringResource(if (preview.exactTitleMatch) R.string.source_preview_exact else R.string.source_preview_estimated))
                    }
                    if (preview.textSampled) {
                        AppText(stringResource(R.string.source_preview_characters, preview.characterCount))
                        if (preview.shortContent) AppText(stringResource(R.string.source_preview_short))
                        if (preview.suspiciousContent) AppText(stringResource(R.string.source_preview_suspicious))
                        if (preview.suspiciousContent && state.canLogin) {
                            MediumPlainButton(onClick = onLogin, text = stringResource(R.string.login))
                        }
                        SelectionContainer { AppText(preview.excerpt) }
                        AppText(stringResource(R.string.source_preview_not_rating))
                    } else AppText(stringResource(R.string.source_preview_not_text))
                    MediumPlainButton(onClick = onRetry, text = stringResource(R.string.refresh))
                }
            }
        },
    )
}
