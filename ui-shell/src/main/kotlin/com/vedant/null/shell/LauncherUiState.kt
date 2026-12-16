package com.vedant.null.shell

import com.vedant.null.core.model.ActionConfirmCard
import com.vedant.null.core.model.ProviderKind
import com.vedant.null.core.model.TurnRecord

data class LauncherUiState(
    val provider: ProviderKind = ProviderKind.ON_DEVICE,
    val providerConfigured: Boolean = false,
    val turns: List<TurnRecord> = emptyList(),
    val pending: ActionConfirmCard? = null,
    val busy: Boolean = false,
    val error: String? = null,
)
