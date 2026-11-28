package io.legado.app.feature.booksource

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.legado.app.R
import io.legado.app.domain.model.SourceFailure
import io.legado.app.domain.model.SourceFailureKind
import io.legado.app.domain.model.SourceHealth
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.widget.components.alert.AppAlertDialog
import io.legado.app.ui.widget.components.button.series.MediumPlainButton
import io.legado.app.ui.widget.components.text.AppText
import java.text.DateFormat
import java.util.Date

@StringRes
fun SourceFailureKind.messageRes(): Int = when (this) {
    SourceFailureKind.LoginRequired -> R.string.source_failure_login
    SourceFailureKind.Verification -> R.string.source_failure_verification
    SourceFailureKind.Timeout -> R.string.source_failure_timeout
    SourceFailureKind.Network -> R.string.source_failure_network
    SourceFailureKind.RateLimited -> R.string.source_failure_rate_limited
    SourceFailureKind.AccessDenied -> R.string.source_failure_access_denied
    SourceFailureKind.NotFound -> R.string.source_failure_not_found
    SourceFailureKind.EmptyContent -> R.string.source_failure_empty
    SourceFailureKind.Rule -> R.string.source_failure_rule
    SourceFailureKind.Certificate -> R.string.source_failure_certificate
    SourceFailureKind.Unknown -> R.string.source_failure_unknown
}

val SourceFailureKind.suggestsLogin: Boolean
    get() = this == SourceFailureKind.LoginRequired || this == SourceFailureKind.Verification

@Composable
fun SourceHealthSummary(health: SourceHealth?) {
    if (health == null) {
        AppText(stringResource(R.string.source_health_unchecked), style = LegadoTheme.typography.bodySmall)
        return
    }
    val dateFormat = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }
    AppText(
        stringResource(R.string.source_health_checked, dateFormat.format(Date(health.checkedAt)), health.elapsedMs),
        style = LegadoTheme.typography.bodySmall,
    )
    AppText(
        health.lastSuccessAt?.let { stringResource(R.string.source_health_success, dateFormat.format(Date(it))) }
            ?: stringResource(R.string.source_health_no_success),
        style = LegadoTheme.typography.bodySmall,
    )
    health.failureKind?.let {
        AppText(stringResource(it.messageRes()), style = LegadoTheme.typography.bodySmall,
            color = LegadoTheme.colorScheme.error)
    }
}

@Composable
fun SourceFailureDialog(
    failure: SourceFailure?,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onLogin: (() -> Unit)? = null,
    onChangeSource: (() -> Unit)? = null,
    onEditSource: (() -> Unit)? = null,
) {
    var showDetails by remember(failure) { mutableStateOf(false) }
    AppAlertDialog(
        show = failure != null,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.source_failure_title),
        confirmText = stringResource(R.string.retry), onConfirm = onRetry,
        dismissText = stringResource(R.string.close), onDismiss = onDismiss,
        content = {
            failure?.let { issue ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppText(stringResource(issue.kind.messageRes()))
                    if (onLogin != null && issue.kind.suggestsLogin) {
                        MediumPlainButton(onClick = onLogin, text = stringResource(R.string.login))
                    }
                    onChangeSource?.let {
                        MediumPlainButton(onClick = it, text = stringResource(R.string.change_origin))
                    }
                    onEditSource?.let {
                        MediumPlainButton(onClick = it, text = stringResource(R.string.edit))
                    }
                    if (issue.detail.isNotBlank()) {
                        MediumPlainButton(onClick = { showDetails = !showDetails }, text = stringResource(R.string.details))
                        if (showDetails) SelectionContainer { AppText(issue.detail) }
                    }
                }
            }
        },
    )
}
