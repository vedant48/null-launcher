package com.vedant.nullapp.shell

import com.vedant.nullapp.core.model.ActionConfirmCard
import com.vedant.nullapp.core.model.ProviderKind
import com.vedant.nullapp.core.model.TurnRecord

data class LauncherUiState(
    val provider: ProviderKind = ProviderKind.ON_DEVICE,
    val providerConfigured: Boolean = false,
    val turns: List<TurnRecord> = emptyList(),
    val pending: ActionConfirmCard? = null,
    val busy: Boolean = false,
    val error: String? = null,
)
