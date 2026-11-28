package io.legado.app.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "book_source_health",
    foreignKeys = [ForeignKey(
        entity = BookSource::class,
        parentColumns = ["bookSourceUrl"], childColumns = ["sourceUrl"],
        onDelete = ForeignKey.CASCADE, onUpdate = ForeignKey.CASCADE,
    )],
)
data class BookSourceHealth(
    @PrimaryKey val sourceUrl: String,
    val checkedAt: Long,
    val lastSuccessAt: Long?,
    val elapsedMs: Long,
    val failureKind: String?,
)
