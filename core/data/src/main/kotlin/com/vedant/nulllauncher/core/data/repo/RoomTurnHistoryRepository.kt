package com.vedant.nulllauncher.core.data.repo

import com.vedant.nulllauncher.core.data.db.TurnDao
import com.vedant.nulllauncher.core.data.db.TurnEntity
import com.vedant.nulllauncher.core.model.CardJson
import com.vedant.nulllauncher.core.model.RouteSource
import com.vedant.nulllauncher.core.model.TurnRecord
import com.vedant.nulllauncher.core.model.TurnStatus
import com.vedant.nulllauncher.core.model.TurnHistoryRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomTurnHistoryRepository @Inject constructor(
    private val dao: TurnDao,
) : TurnHistoryRepository {

    override fun observeRecent(limit: Int): Flow<List<TurnRecord>> =
        dao.observeRecent(limit).map { rows -> rows.map { it.toRecord() } }

    override suspend fun record(turn: TurnRecord) {
        dao.upsert(turn.toEntity())
    }

    override suspend fun updateStatus(id: String, status: TurnStatus) {
        dao.updateStatus(id, status.name)
    }

    override suspend fun clear() {
        dao.clear()
    }

    private fun TurnEntity.toRecord(): TurnRecord = TurnRecord(
        id = id,
        prompt = prompt,
        card = cardJson?.let { CardJson.decodeCard(it) },
        createdAt = createdAt,
        status = runCatching { TurnStatus.valueOf(status) }.getOrDefault(TurnStatus.ANSWERED),
        source = runCatching { RouteSource.valueOf(source) }.getOrDefault(RouteSource.FAST_PATH),
    )

    private fun TurnRecord.toEntity(): TurnEntity = TurnEntity(
        id = id,
        prompt = prompt,
        cardJson = card?.let { CardJson.encodeCard(it) },
        createdAt = createdAt,
        status = status.name,
        source = source.name,
    )
}
