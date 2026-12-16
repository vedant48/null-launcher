package com.vedant.nulllauncher.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedant.nulllauncher.agent.provider.ProviderRegistry
import com.vedant.nulllauncher.agent.router.Ids
import com.vedant.nulllauncher.agent.router.IntentRouter
import com.vedant.nulllauncher.agent.router.RouterOutcome
import com.vedant.nulllauncher.core.model.ActionConfirmCard
import com.vedant.nulllauncher.core.model.ProviderKind
import com.vedant.nulllauncher.core.model.RouteSource
import com.vedant.nulllauncher.core.model.ShellPreferencesRepository
import com.vedant.nulllauncher.core.model.TurnHistoryRepository
import com.vedant.nulllauncher.core.model.TurnRecord
import com.vedant.nulllauncher.core.model.TurnStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LauncherViewModel @Inject constructor(
    private val router: IntentRouter,
    private val history: TurnHistoryRepository,
    private val preferences: ShellPreferencesRepository,
    private val providers: ProviderRegistry,
) : ViewModel() {

    private data class Transient(
        val busy: Boolean = false,
        val pending: ActionConfirmCard? = null,
        val pendingTurnId: String? = null,
        val error: String? = null,
    )

    private val transient = MutableStateFlow(Transient())

    val state: StateFlow<LauncherUiState> = combine(
        transient,
        history.observeRecent(HISTORY_LIMIT),
        preferences.provider,
    ) { local, turns, provider ->
        LauncherUiState(
            provider = provider,
            providerConfigured = providers.isConfigured(provider),
            turns = turns,
            pending = local.pending,
            busy = local.busy,
            error = local.error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(),
    )

    fun submit(raw: String) {
        val text = raw.trim()
        if (text.isEmpty() || transient.value.busy) return
        viewModelScope.launch {
            transient.update { it.copy(busy = true, error = null) }
            val recent = state.value.turns.map { it.prompt }.asReversed()
            val provider = preferences.provider.first()
            val outcome = router.route(text, provider, recent)
            val turnId = Ids.newTurnId()
            record(turnId, text, outcome)
            transient.update {
                it.copy(
                    busy = false,
                    pending = outcome.card as? ActionConfirmCard,
                    pendingTurnId = turnId,
                    error = outcome.error,
                )
            }
        }
    }

    fun confirm() {
        val card = transient.value.pending ?: return
        val turnId = transient.value.pendingTurnId
        viewModelScope.launch {
            transient.update { it.copy(busy = true, pending = null) }
            val outcome = router.confirm(card.action, RouteSource.MODEL)
            if (turnId != null) {
                history.updateStatus(turnId, if (outcome.error == null) TurnStatus.EXECUTED else TurnStatus.FAILED)
            }
            record(Ids.newTurnId(), card.headline, outcome)
            transient.update { it.copy(busy = false, pendingTurnId = null, error = outcome.error) }
        }
    }

    fun dismiss() {
        val turnId = transient.value.pendingTurnId
        transient.update { it.copy(pending = null, pendingTurnId = null) }
        if (turnId != null) {
            viewModelScope.launch { history.updateStatus(turnId, TurnStatus.DISMISSED) }
        }
    }

    fun useProvider(kind: ProviderKind) {
        viewModelScope.launch { preferences.setProvider(kind) }
    }

    fun clearHistory() {
        viewModelScope.launch { history.clear() }
    }

    fun dismissError() {
        transient.update { it.copy(error = null) }
    }

    private suspend fun record(turnId: String, prompt: String, outcome: RouterOutcome) {
        val status = when {
            outcome.error != null -> TurnStatus.FAILED
            outcome.pendingAction != null -> TurnStatus.AWAITING_CONFIRMATION
            else -> TurnStatus.ANSWERED
        }
        history.record(
            TurnRecord(
                id = turnId,
                prompt = prompt,
                card = outcome.card,
                createdAt = System.currentTimeMillis(),
                status = status,
                source = outcome.source,
            ),
        )
    }

    companion object {
        private const val HISTORY_LIMIT = 12
    }
}
