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

class OpenAiAgentProvider @Inject constructor(
    private val client: HttpClient,
    private val keys: AgentKeys,
    private val config: AgentConfig,
) : AgentProvider {

    override val kind: ProviderKind = ProviderKind.OPENAI

    override val isConfigured: Boolean get() = keys.openAi.isNotBlank()

    override suspend fun respond(request: AgentRequest): ProviderResult = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext ProviderResult.Failure("No OpenAI key configured")

        val body = buildJsonObject {
            put("model", config.openAiModel)
            put("temperature", 0.2)
            put("response_format", buildJsonObject { put("type", "json_object") })
            put("messages", buildJsonArray {
                add(
                    buildJsonObject {
                        put("role", "system")
                        put("content", CardContract.SYSTEM_PROMPT)
                    },
                )
                add(
                    buildJsonObject {
                        put("role", "user")
                        put("content", CardContract.userPrompt(request))
                    },
                )
            })
        }

        try {
            val response = client.post("${config.openAiBaseUrl}/chat/completions") {
                header("Authorization", "Bearer ${keys.openAi}")
                contentType(ContentType.Application.Json)
                setBody(body.toString())
            }
            val payload = response.bodyAsText()
            if (!response.status.isSuccess()) {
                return@withContext ProviderResult.Failure(
                    ProviderResponses.errorMessage(payload) ?: "OpenAI returned HTTP ${response.status.value}",
                )
            }
            val text = extractText(payload)
                ?: return@withContext ProviderResult.Failure("OpenAI returned an empty answer")
            val cards = ProviderCardParser.parse(text)
            if (cards.isEmpty()) {
                ProviderResult.Failure("OpenAI returned a card the shell cannot render")
            } else {
                ProviderResult.Cards(cards)
            }
        } catch (t: Throwable) {
            ProviderResult.Failure(t.message ?: "OpenAI call failed")
        }
    }

    private fun extractText(payload: String): String? {
        val root = runCatching { Json.parseToJsonElement(payload).jsonObject }.getOrNull() ?: return null
        val choice = root["choices"]?.jsonArray?.firstOrNull()?.jsonObject ?: return null
        val content = choice["message"]?.jsonObject?.get("content")?.jsonPrimitive?.content
        return content?.ifBlank { null }
    }
}
