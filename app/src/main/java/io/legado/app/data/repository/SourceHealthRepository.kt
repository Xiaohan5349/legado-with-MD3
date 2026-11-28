package io.legado.app.data.repository

import io.legado.app.data.dao.BookSourceHealthDao
import io.legado.app.domain.gateway.SourceHealthGateway
import io.legado.app.domain.model.SourceFailureKind
import io.legado.app.domain.model.SourceHealth
import kotlinx.coroutines.flow.map

class SourceHealthRepository(private val dao: BookSourceHealthDao) : SourceHealthGateway {
    override fun observeAll() = dao.observeAll().map { records ->
        records.associate { record ->
            record.sourceUrl to SourceHealth(
                record.sourceUrl, record.checkedAt, record.lastSuccessAt, record.elapsedMs,
                record.failureKind?.let { value ->
                    SourceFailureKind.entries.find { it.name == value } ?: SourceFailureKind.Unknown
                },
            )
        }
    }

    override suspend fun record(sourceUrl: String, elapsedMs: Long, failureKind: SourceFailureKind?) {
        dao.record(sourceUrl, System.currentTimeMillis(), elapsedMs.coerceAtLeast(0), failureKind?.name)
    }
}
