package io.legado.app.domain.usecase

import io.legado.app.data.entities.Book
import io.legado.app.data.repository.classifySourceFailure
import io.legado.app.domain.model.SourcePreview
import io.legado.app.domain.model.sampleSourceContent
import io.legado.app.help.book.isAudio
import io.legado.app.help.book.isImage
import io.legado.app.help.book.isVideo
import io.legado.app.help.book.isWebFile
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.coroutineContext

class PreviewBookSourceUseCase(
    private val chapters: GetChapterContentUseCase,
) {
    suspend fun execute(current: Book, candidate: Book): SourcePreview {
        return withTimeout(30_000) {
            if (candidate.isWebFile) return@withTimeout SourcePreview(0, "", false, false)
            // Work on a copy: browsing must not change reading progress or save chapter content.
            val book = candidate.copy()
            val (toc, _) = chapters.getToc(book)
            if (toc.isEmpty()) throw io.legado.app.exception.TocEmptyException("目录为空")
            val index = chapters.getDurChapterIndex(
                current.durChapterIndex, current.durChapterTitle.orEmpty(), toc, current.totalChapterNum,
            ).coerceIn(toc.indices)
            val chapter = toc[index]
            val exact = current.durChapterTitle?.trim()?.takeIf { it.isNotEmpty() } == chapter.title.trim()
            val base = SourcePreview(toc.size, chapter.title, exact, false)
            if (book.isAudio || book.isImage || book.isVideo) return@withTimeout base
            try {
                val text = chapters.getContent(book, chapter, toc.getOrNull(index + 1)?.url ?: toc.first().url)
                sampleSourceContent(text).copy(
                    chapterCount = toc.size, chapterTitle = chapter.title, exactTitleMatch = exact,
                )
            } catch (error: Exception) {
                coroutineContext.ensureActive()
                base.copy(failure = classifySourceFailure(error))
            }
        }
    }
}
