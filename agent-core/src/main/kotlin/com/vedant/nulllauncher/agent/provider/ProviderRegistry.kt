package com.vedant.nulllauncher.agent.provider

import com.vedant.nulllauncher.core.model.ProviderKind
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.jvm.JvmSuppressWildcards

@Singleton
class ProviderRegistry @Inject constructor(
    private val providers: Set<@JvmSuppressWildcards AgentProvider>,
) {

    fun get(kind: ProviderKind): AgentProvider =
        providers.firstOrNull { it.kind == kind } ?: onDevice()

    /** The preferred provider when it has a key, otherwise the on-device one. */
    fun resolve(preferred: ProviderKind): AgentProvider =
        get(preferred).let { if (it.isConfigured) it else onDevice() }

    fun isConfigured(kind: ProviderKind): Boolean = get(kind).isConfigured

    private fun onDevice(): AgentProvider =
        providers.first { it.kind == ProviderKind.ON_DEVICE }
}
