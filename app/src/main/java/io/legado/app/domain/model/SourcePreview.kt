package io.legado.app.domain.model

import androidx.compose.runtime.Stable

@Stable
data class SourcePreview(
    val chapterCount: Int,
    val chapterTitle: String,
    val exactTitleMatch: Boolean,
    val textSampled: Boolean,
    val characterCount: Int = 0,
    val excerpt: String = "",
    val shortContent: Boolean = false,
    val suspiciousContent: Boolean = false,
    val failure: SourceFailure? = null,
)

/** Heuristic hints, not a source rating or proof of correctness. */
fun sampleSourceContent(text: String): SourcePreview {
    val cleaned = text.replace(Regex("<[^>]*>"), " ").trim()
    val suspicious = cleaned.contains('\uFFFD') ||
        Regex("请先登录|请登录后|验证码|访问过于频繁|enable javascript|verify you are human", RegexOption.IGNORE_CASE)
            .containsMatchIn(cleaned)
    return SourcePreview(
        chapterCount = 0, chapterTitle = "", exactTitleMatch = false, textSampled = true,
        characterCount = cleaned.count { !it.isWhitespace() },
        excerpt = cleaned.take(700), shortContent = cleaned.count { !it.isWhitespace() } < 200,
        suspiciousContent = suspicious,
    )
}
