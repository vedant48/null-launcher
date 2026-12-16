package com.vedant.nullapp.agent.router

import com.vedant.nullapp.agent.link.ExecutionResult
import com.vedant.nullapp.core.model.GenUiCard
import com.vedant.nullapp.core.model.PendingAction
import com.vedant.nullapp.core.model.RouteSource

/**
 * One routed turn. [pendingAction] is set only when the shell must wait for a
 * tap; [execution] is set when the action already ran.
 */
data class RouterOutcome(
    val source: RouteSource,
    val card: GenUiCard? = null,
    val pendingAction: PendingAction? = null,
    val execution: ExecutionResult? = null,
    val error: String? = null,
)
