package com.vedant.nulllauncher.agent.provider

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal object ProviderResponses {

    /** Pulls `error.message` out of a provider error body when there is one. */
    fun errorMessage(payload: String): String? {
        val root = runCatching { Json.parseToJsonElement(payload).jsonObject }.getOrNull() ?: return null
        val error = root["error"]?.jsonObject ?: return null
        return error["message"]?.jsonPrimitive?.content
    }
}
