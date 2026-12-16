package com.vedant.nulllauncher.shell

import com.vedant.nulllauncher.core.model.ActionConfirmCard
import com.vedant.nulllauncher.core.model.ProviderKind
import com.vedant.nulllauncher.core.model.TurnRecord

data class LauncherUiState(
    val provider: ProviderKind = ProviderKind.ON_DEVICE,
    val providerConfigured: Boolean = false,
    val turns: List<TurnRecord> = emptyList(),
    val pending: ActionConfirmCard? = null,
    val busy: Boolean = false,
    val error: String? = null,
)
