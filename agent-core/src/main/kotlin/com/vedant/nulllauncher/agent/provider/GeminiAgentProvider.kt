package com.vedant.nulllauncher.agent.provider

import com.vedant.nulllauncher.core.model.ProviderKind
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

class GeminiAgentProvider @Inject constructor(
    private val client: HttpClient,
    private val keys: AgentKeys,
    private val config: AgentConfig,
) : AgentProvider {

    override val kind: ProviderKind = ProviderKind.GEMINI

    override val isConfigured: Boolean get() = keys.gemini.isNotBlank()

    override suspend fun respond(request: AgentRequest): ProviderResult = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext ProviderResult.Failure("No Gemini key configured")

        val body = buildJsonObject {
            put(
                "systemInstruction",
                buildJsonObject {
                    put("parts", buildJsonArray {
                        add(buildJsonObject { put("text", CardContract.SYSTEM_PROMPT) })
                    })
                },
            )
            put("contents", buildJsonArray {
                add(
                    buildJsonObject {
                        put("role", "user")
                        put("parts", buildJsonArray {
                            add(buildJsonObject { put("text", CardContract.userPrompt(request)) })
                        })
                    },
                )
            })
            put(
                "generationConfig",
                buildJsonObject {
                    put("responseMimeType", "application/json")
                    put("temperature", 0.2)
                },
            )
        }

        try {
            val response = client.post("${config.geminiBaseUrl}/models/${config.geminiModel}:generateContent") {
                header("x-goog-api-key", keys.gemini)
                contentType(ContentType.Application.Json)
                setBody(body.toString())
            }
            val payload = response.bodyAsText()
            if (!response.status.isSuccess()) {
                return@withContext ProviderResult.Failure(
                    ProviderResponses.errorMessage(payload) ?: "Gemini returned HTTP ${response.status.value}",
                )
            }
            val text = extractText(payload)
                ?: return@withContext ProviderResult.Failure("Gemini returned an empty answer")
            val cards = ProviderCardParser.parse(text)
            if (cards.isEmpty()) {
                ProviderResult.Failure("Gemini returned a card the shell cannot render")
            } else {
                ProviderResult.Cards(cards)
            }
        } catch (t: Throwable) {
            ProviderResult.Failure(t.message ?: "Gemini call failed")
        }
    }

    private fun extractText(payload: String): String? {
        val root = runCatching { Json.parseToJsonElement(payload).jsonObject }.getOrNull() ?: return null
        val candidate = root["candidates"]?.jsonArray?.firstOrNull()?.jsonObject ?: return null
        val parts = candidate["content"]?.jsonObject?.get("parts")?.jsonArray ?: return null
        val text = parts.mapNotNull { it.jsonObject["text"]?.jsonPrimitive?.content }.joinToString("")
        return text.ifBlank { null }
    }
}
