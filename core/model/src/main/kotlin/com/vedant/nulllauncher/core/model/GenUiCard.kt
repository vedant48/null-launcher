package com.vedant.nulllauncher.core.model

import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * The only shapes the shell knows how to render. The intent router and every
 * [com.vedant.nulllauncher.core.model.GenUiCard] producer speak this schema; nothing
 * reaches Compose without passing through it.
 */
@Serializable(with = GenUiCardSerializer::class)
sealed interface GenUiCard {
    val id: String
    val type: String
    val headline: String
}

object GenUiCardSerializer : JsonContentPolymorphicSerializer<GenUiCard>(GenUiCard::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<GenUiCard> {
        val type = element.jsonObject["type"]?.jsonPrimitive?.content
        return when (type) {
            SummaryCard.TYPE -> SummaryCard.serializer()
            ComparisonCard.TYPE -> ComparisonCard.serializer()
            ActionConfirmCard.TYPE -> ActionConfirmCard.serializer()
            else -> throw SerializationException("Unsupported card type: $type")
        }
    }
}

/** A short, readable answer: headline plus a few scannable lines. */
@Serializable
data class SummaryCard(
    override val id: String,
    override val headline: String,
    val body: String,
    val bullets: List<String> = emptyList(),
    val source: String? = null,
    override val type: String = TYPE,
) : GenUiCard {
    companion object {
        const val TYPE = "summary"
    }
}

/** Side-by-side comparison with a single recommended option. */
@Serializable
data class ComparisonCard(
    override val id: String,
    override val headline: String,
    val options: List<String>,
    val rows: List<ComparisonRow>,
    val recommendation: String? = null,
    override val type: String = TYPE,
) : GenUiCard {
    companion object {
        const val TYPE = "comparison"
    }
}

@Serializable
data class ComparisonRow(
    val label: String,
    val values: List<String>,
)

/**
 * Anything irreversible: the shell renders the action and waits for an
 * explicit tap before [com.vedant.nulllauncher.agent.link.LinkExecutor] runs it.
 */
@Serializable
data class ActionConfirmCard(
    override val id: String,
    override val headline: String,
    val detail: String,
    val action: PendingAction,
    override val type: String = TYPE,
) : GenUiCard {
    companion object {
        const val TYPE = "action_confirm"
    }
}
