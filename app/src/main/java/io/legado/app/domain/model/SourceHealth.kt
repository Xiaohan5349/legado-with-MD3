package io.legado.app.domain.model

import androidx.compose.runtime.Stable

enum class SourceFailureKind {
    LoginRequired, Verification, Timeout, Network, RateLimited, AccessDenied,
    NotFound, EmptyContent, Rule, Certificate, Unknown,
}

@Stable
data class SourceFailure(val kind: SourceFailureKind, val detail: String)

/** Device-local check results, independent of imported/exported source rules. */
@Stable
data class SourceHealth(
    val sourceUrl: String,
    val checkedAt: Long,
    val lastSuccessAt: Long?,
    val elapsedMs: Long,
    val failureKind: SourceFailureKind?,
)

enum class SourceFailureStage { BookInfo, TableOfContents, Content }

@Stable
data class ReaderSourceFailure(
    val bookUrl: String,
    val chapterIndex: Int,
    val stage: SourceFailureStage,
    val failure: SourceFailure,
)
