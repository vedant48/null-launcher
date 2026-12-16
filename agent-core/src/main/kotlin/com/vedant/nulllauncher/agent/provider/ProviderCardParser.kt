package com.vedant.nulllauncher.agent.provider

import com.vedant.nulllauncher.core.model.CardJson
import com.vedant.nulllauncher.core.model.GenUiCard
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

/** Turns whatever the model said into cards, or nothing at all. */
object ProviderCardParser {

    fun parse(raw: String): List<GenUiCard> {
        val cleaned = stripFence(raw).trim()
        if (cleaned.isEmpty()) return emptyList()
        val root = runCatching { Json.parseToJsonElement(cleaned) }.getOrNull() ?: return emptyList()
        val elements = cardElements(root)
        return elements.mapNotNull { element ->
            runCatching { CardJson.format.decodeFromJsonElement(GenUiCard.serializer(), element) }.getOrNull()
        }
    }

    private fun cardElements(root: JsonElement): List<JsonElement> = when (root) {
        is JsonArray -> root.toList()
        is JsonObject -> when {
            root["cards"] is JsonArray -> root["cards"]!!.jsonArray.toList()
            root["card"] is JsonObject -> listOf(root["card"]!!.jsonObject)
            root.containsKey("type") -> listOf(root)
            else -> emptyList()
        }
        else -> emptyList()
    }

    private fun stripFence(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("```")) return trimmed
        val withoutOpen = trimmed.removePrefix("```json").removePrefix("```")
        return withoutOpen.substringBeforeLast("```").trim()
    }
}
