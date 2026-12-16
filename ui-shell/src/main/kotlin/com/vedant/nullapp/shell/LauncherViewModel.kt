package com.vedant.nullapp.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedant.nullapp.agent.provider.ProviderRegistry
import com.vedant.nullapp.agent.router.Ids
import com.vedant.nullapp.agent.router.IntentRouter
import com.vedant.nullapp.agent.router.RouterOutcome
import android.content.Intent
import com.vedant.nullapp.core.model.ActionConfirmCard
import com.vedant.nullapp.core.model.ActionKind
import com.vedant.nullapp.core.model.PendingAction
import com.vedant.nullapp.core.model.RiskLevel
import com.vedant.nullapp.core.model.ProviderKind
import com.vedant.nullapp.core.model.RouteSource
import com.vedant.nullapp.core.model.ShellPreferencesRepository
import com.vedant.nullapp.core.model.TurnHistoryRepository
import com.vedant.nullapp.core.model.TurnRecord
import com.vedant.nullapp.core.model.TurnStatus
import com.vedant.nullapp.updater.AppVersion
import com.vedant.nullapp.updater.UpdateRepository
import com.vedant.nullapp.updater.UpdateState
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
    private val updater: UpdateRepository,
    private val appVersion: AppVersion,
) : ViewModel() {

    init {
        viewModelScope.launch { updater.check(appVersion.versionCode) }
    }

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
        updater.state,
    ) { local, turns, provider, update ->
        LauncherUiState(
            provider = provider,
            providerConfigured = providers.isConfigured(provider),
            turns = turns,
            pending = local.pending,
            busy = local.busy,
            error = local.error,
            update = update,
            canInstallUpdate = updater.canInstall(),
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

    /** Puts an install card in front of the user instead of installing anything. */
    fun requestUpdate() {
        val available = updater.state.value as? UpdateState.Available ?: return
        transient.update {
            it.copy(
                pending = ActionConfirmCard(
                    id = Ids.newCardId(),
                    headline = "Install Null ${available.versionName}",
                    detail = "Downloads the ${available.assetKey} APK, checks it against the published SHA-256, then opens the system installer. Nothing installs until you tap through that too.",
                    action = PendingAction(
                        kind = ActionKind.INSTALL_UPDATE,
                        label = "Install update",
                        target = available.assetKey,
                        risk = RiskLevel.HIGH,
                    ),
                ),
                pendingTurnId = null,
                error = null,
            )
        }
    }

    fun updatePermissionIntent(): Intent = updater.permissionIntent()

    fun dismissUpdate() = updater.dismiss()

    fun confirm() {
        val card = transient.value.pending ?: return
        if (card.action.kind == ActionKind.INSTALL_UPDATE) {
            installUpdate(card)
            return
        }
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

    private fun installUpdate(card: ActionConfirmCard) {
        viewModelScope.launch {
            transient.update { it.copy(busy = true, pending = null) }
            val started = updater.downloadAndInstall(card.headline.removePrefix("Install Null "), card.action.target)
            record(
                Ids.newTurnId(),
                card.headline,
                RouterOutcome(
                    source = RouteSource.MODEL,
                    error = if (started) null else "The update did not install",
                ),
            )
            transient.update { it.copy(busy = false) }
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
