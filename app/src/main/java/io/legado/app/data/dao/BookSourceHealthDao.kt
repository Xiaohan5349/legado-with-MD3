package io.legado.app.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import io.legado.app.data.entities.BookSourceHealth

@Dao
interface BookSourceHealthDao {
    @Query("SELECT * FROM book_source_health")
    fun observeAll(): Flow<List<BookSourceHealth>>

    /** Preserve the last success when a later check fails; ignore a deleted source. */
    @Transaction
    suspend fun record(sourceUrl: String, checkedAt: Long, elapsedMs: Long, failureKind: String?) {
        insertIfPresent(sourceUrl, checkedAt, elapsedMs, failureKind)
        updateResult(sourceUrl, checkedAt, elapsedMs, failureKind)
    }

    @Query("""INSERT OR IGNORE INTO book_source_health (sourceUrl, checkedAt, lastSuccessAt, elapsedMs, failureKind)
        SELECT :sourceUrl, :checkedAt, NULL, :elapsedMs, :failureKind
        WHERE EXISTS (SELECT 1 FROM book_sources WHERE bookSourceUrl = :sourceUrl)""")
    suspend fun insertIfPresent(sourceUrl: String, checkedAt: Long, elapsedMs: Long, failureKind: String?)

    @Query("""UPDATE book_source_health SET checkedAt = :checkedAt, elapsedMs = :elapsedMs,
        lastSuccessAt = CASE WHEN :failureKind IS NULL THEN :checkedAt ELSE lastSuccessAt END,
        failureKind = :failureKind WHERE sourceUrl = :sourceUrl""")
    suspend fun updateResult(sourceUrl: String, checkedAt: Long, elapsedMs: Long, failureKind: String?)
}
