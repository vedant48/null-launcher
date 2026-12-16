package com.vedant.null.core.model

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * Single JSON dialect for cards: model output, Room storage and the router all
 * go through here so the schema can only drift in one place.
 */
object CardJson {
    val format: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
        isLenient = true
    }

    private val cardSerializer = GenUiCard.serializer()
    private val listSerializer = ListSerializer(cardSerializer)

    fun encodeCard(card: GenUiCard): String = format.encodeToString(cardSerializer, card)

    fun decodeCard(raw: String): GenUiCard? =
        runCatching { format.decodeFromString(cardSerializer, raw) }.getOrNull()

    fun encodeCards(cards: List<GenUiCard>): String = format.encodeToString(listSerializer, cards)

    fun decodeCards(raw: String): List<GenUiCard> =
        runCatching { format.decodeFromString(listSerializer, raw) }.getOrDefault(emptyList())
}
