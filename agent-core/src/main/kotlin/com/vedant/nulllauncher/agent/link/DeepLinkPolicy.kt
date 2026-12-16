package com.vedant.nulllauncher.agent.link

import java.net.URI
import java.net.URLDecoder

/**
 * Every uri the agent wants to open passes through here first. The point is to
 * keep model output from steering the shell into schemes that can leak data or
 * hand a component an explicit intent.
 */
object DeepLinkPolicy {

    private val allowedSchemes = setOf(
        "https", "http", "upi", "tel", "mailto", "sms", "geo", "market",
    )

    private val blockedSchemes = setOf(
        "javascript", "file", "content", "intent", "data", "blob", "about",
    )

    fun validate(raw: String): LinkDecision {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return LinkDecision.Rejected("empty link")
        if (trimmed.any { it.isWhitespace() }) return LinkDecision.Rejected("link contains whitespace")

        val candidate = normalize(trimmed)
        val uri = runCatching { URI(candidate) }.getOrNull()
            ?: return LinkDecision.Rejected("not a valid uri")

        val scheme = uri.scheme?.lowercase() ?: return LinkDecision.Rejected("link has no scheme")
        if (scheme in blockedSchemes) return LinkDecision.Rejected("blocked scheme: $scheme")
        if (scheme !in allowedSchemes) return LinkDecision.Rejected("unsupported scheme: $scheme")

        when (scheme) {
            "https", "http" -> {
                val host = uri.host ?: return LinkDecision.Rejected("web link has no host")
                if (!host.contains('.')) return LinkDecision.Rejected("web link host is not a domain")
            }
            "upi" -> {
                val params = queryParams(uri.rawQuery)
                if (params["pa"].isNullOrBlank()) {
                    return LinkDecision.Rejected("upi link needs a payee address (pa)")
                }
            }
            "tel", "sms", "mailto" -> if (uri.schemeSpecificPart.isNullOrBlank()) {
                return LinkDecision.Rejected("$scheme link has no target")
            }
        }

        return LinkDecision.Allowed(candidate)
    }

    /** "youtube.com/watch?v=1" becomes "https://youtube.com/watch?v=1". */
    fun normalize(raw: String): String {
        val trimmed = raw.trim()
        if (Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:").containsMatchIn(trimmed)) return trimmed
        return "https://$trimmed"
    }

    fun isWebLink(raw: String): Boolean {
        val scheme = runCatching { URI(normalize(raw)).scheme?.lowercase() }.getOrNull() ?: return false
        return scheme == "http" || scheme == "https"
    }

    private fun queryParams(rawQuery: String?): Map<String, String> {
        if (rawQuery.isNullOrBlank()) return emptyMap()
        return rawQuery.split('&').mapNotNull { pair ->
            val idx = pair.indexOf('=')
            if (idx <= 0) {
                null
            } else {
                val key = URLDecoder.decode(pair.substring(0, idx), "UTF-8")
                val value = URLDecoder.decode(pair.substring(idx + 1), "UTF-8")
                key to value
            }
        }.toMap()
    }
}

sealed interface LinkDecision {
    data class Allowed(val uri: String) : LinkDecision
    data class Rejected(val reason: String) : LinkDecision
}
