package com.vedant.nulllauncher.agent.provider

import com.vedant.nulllauncher.agent.router.Ids
import com.vedant.nulllauncher.core.model.GenUiCard
import com.vedant.nulllauncher.core.model.ProviderKind
import com.vedant.nulllauncher.core.model.SummaryCard
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

/**
 * The provider the shell falls back to when no model key is configured. It
 * answers only what it can answer truthfully on-device and says so plainly
 * instead of inventing an answer.
 */
class OnDeviceAgentProvider @Inject constructor() : AgentProvider {

    override val kind: ProviderKind = ProviderKind.ON_DEVICE

    override val isConfigured: Boolean = true

    override suspend fun respond(request: AgentRequest): ProviderResult {
        val text = request.prompt.trim()
        val lower = text.lowercase(Locale.ROOT)
        val card: GenUiCard = when {
            lower.startsWith("time") || lower.contains("what time") || lower.contains("what day") ->
                clockCard()

            lower.contains("what can you do") || lower == "help" || lower == "hi" || lower == "hello" ->
                capabilityCard()

            else -> noModelCard()
        }
        return ProviderResult.Cards(listOf(card))
    }

    private fun clockCard(): SummaryCard {
        val now = ZonedDateTime.now()
        val time = now.format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
        val date = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
        return SummaryCard(
            id = Ids.newCardId(),
            headline = time,
            body = date,
            source = "device clock",
        )
    }

    private fun capabilityCard(): SummaryCard = SummaryCard(
        id = Ids.newCardId(),
        headline = "What runs without a model",
        body = "Deep links and app launches are handled on-device in milliseconds. Everything else needs a model key.",
        bullets = listOf(
            "open maps",
            "directions to Indiranagar",
            "play lofi beats on spotify",
            "search kotlin flows",
            "youtube.com",
        ),
    )

    private fun noModelCard(): SummaryCard = SummaryCard(
        id = Ids.newCardId(),
        headline = "No model configured",
        body = "Null has no API key yet, so it will not guess an answer. Add one and this command will be answered by the model.",
        bullets = listOf(
            "Put GEMINI_API_KEY or OPENAI_API_KEY in local.properties",
            "Or export the same variable before a build",
            "Rebuild; the key is never committed",
        ),
        source = "on-device",
    )
}
