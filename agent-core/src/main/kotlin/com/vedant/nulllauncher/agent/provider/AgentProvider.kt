package com.vedant.nulllauncher.agent.provider

import com.vedant.nulllauncher.core.model.GenUiCard
import com.vedant.nulllauncher.core.model.ProviderKind

/**
 * The one seam between the shell and a model vendor. Adding a provider means
 * implementing this and binding it into the set; nothing above it changes.
 */
interface AgentProvider {
    val kind: ProviderKind
    val isConfigured: Boolean
    suspend fun respond(request: AgentRequest): ProviderResult
}

data class AgentRequest(
    val prompt: String,
    val recentPrompts: List<String> = emptyList(),
)

sealed interface ProviderResult {
    data class Cards(val cards: List<GenUiCard>) : ProviderResult
    data class Failure(val message: String) : ProviderResult
}

/** Keys come from BuildConfig, which reads local.properties or the environment. */
data class AgentKeys(
    val gemini: String,
    val openAi: String,
)

data class AgentConfig(
    val geminiModel: String,
    val openAiModel: String,
    val geminiBaseUrl: String = "https://generativelanguage.googleapis.com/v1beta",
    val openAiBaseUrl: String = "https://api.openai.com/v1",
)
