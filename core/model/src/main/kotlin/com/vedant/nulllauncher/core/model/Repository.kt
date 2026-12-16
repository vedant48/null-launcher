package com.vedant.nulllauncher.core.model

import kotlinx.coroutines.flow.Flow

interface TurnHistoryRepository {
    fun observeRecent(limit: Int): Flow<List<TurnRecord>>
    suspend fun record(turn: TurnRecord)
    suspend fun updateStatus(id: String, status: TurnStatus)
    suspend fun clear()
}

interface ShellPreferencesRepository {
    val provider: Flow<ProviderKind>
    suspend fun setProvider(kind: ProviderKind)
}
