package io.legado.app.domain.gateway

import io.legado.app.domain.model.SourceFailureKind
import io.legado.app.domain.model.SourceHealth
import kotlinx.coroutines.flow.Flow

interface SourceHealthGateway {
    fun observeAll(): Flow<Map<String, SourceHealth>>
    suspend fun record(sourceUrl: String, elapsedMs: Long, failureKind: SourceFailureKind? = null)
}
