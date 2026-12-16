package com.vedant.nulllauncher.agent.router

import com.vedant.nulllauncher.core.model.RiskLevel
import javax.inject.Inject
import java.net.URLEncoder

/** What a deterministic parse decided, before anything is executed. */
sealed interface FastPathMatch {
    data class OpenApp(val appName: String) : FastPathMatch
    data class OpenLink(val label: String, val uri: String, val risk: RiskLevel) : FastPathMatch
    data class WebSearch(val query: String) : FastPathMatch
}

/**
 * The API-first rule from the product spec: anything that a deep link can
 * answer is answered here in milliseconds, without a model round trip.
 * Everything this returns is still validated by DeepLinkPolicy before it runs.
 */
class FastPathMatcher @Inject constructor() {

    private val openCommand = Regex("^(?:open|launch|start)\\s+(?:the\\s+)?(.+)$", RegexOption.IGNORE_CASE)
    private val directions = Regex(
        "^(?:directions? to|navigate to|take me to|route to)\\s+(.+)$",
        RegexOption.IGNORE_CASE,
    )
    private val spotifySearch = Regex(
        "^(?:play|search spotify for)\\s+(.+?)\\s+on spotify$",
        RegexOption.IGNORE_CASE,
    )
    private val youtubeSearch = Regex(
        "^(?:play|search youtube for|find on youtube)\\s+(.+?)(?:\\s+on youtube)?$",
        RegexOption.IGNORE_CASE,
    )
    private val webSearch = Regex(
        "^(?:search|google|look up)\\s+(?:for\\s+)?(.+)$",
        RegexOption.IGNORE_CASE,
    )
    private val bareDomain = Regex(
        "^(?:https?://)?(?:[\\w-]+\\.)+[a-z]{2,}(?:[/?#]\\S*)?$",
        RegexOption.IGNORE_CASE,
    )

    fun match(raw: String): FastPathMatch? {
        val text = raw.trim().trimEnd('.', '!', '?')
        if (text.isEmpty()) return null

        openCommand.matchEntire(text)?.let { match ->
            val rest = match.groupValues[1].trim()
            if (rest.isEmpty()) return null
            return if (bareDomain.matches(rest)) {
                val uri = if (rest.startsWith("http", ignoreCase = true)) rest else "https://$rest"
                FastPathMatch.OpenLink(label = "Open ${hostOf(uri)}", uri = uri, risk = RiskLevel.LOW)
            } else {
                FastPathMatch.OpenApp(rest)
            }
        }

        directions.matchEntire(text)?.let { match ->
            val destination = match.groupValues[1].trim()
            if (destination.isEmpty()) return null
            return FastPathMatch.OpenLink(
                label = "Directions to $destination",
                uri = "https://www.google.com/maps/dir/?api=1&destination=${encode(destination)}",
                risk = RiskLevel.LOW,
            )
        }

        spotifySearch.matchEntire(text)?.let { match ->
            val query = match.groupValues[1].trim()
            if (query.isEmpty()) return null
            return FastPathMatch.OpenLink(
                label = "Spotify search",
                uri = "https://open.spotify.com/search/${encode(query)}",
                risk = RiskLevel.LOW,
            )
        }

        youtubeSearch.matchEntire(text)?.let { match ->
            val query = match.groupValues[1].trim()
            if (query.isEmpty()) return null
            return FastPathMatch.OpenLink(
                label = "YouTube search",
                uri = "https://www.youtube.com/results?search_query=${encode(query)}",
                risk = RiskLevel.LOW,
            )
        }

        webSearch.matchEntire(text)?.let { match ->
            val query = match.groupValues[1].trim()
            if (query.isEmpty()) return null
            return FastPathMatch.WebSearch(query)
        }

        if (bareDomain.matches(text)) {
            val uri = if (text.startsWith("http", ignoreCase = true)) text else "https://$text"
            return FastPathMatch.OpenLink(label = "Open ${hostOf(uri)}", uri = uri, risk = RiskLevel.LOW)
        }

        return null
    }

    private fun hostOf(uri: String): String =
        uri.removePrefix("https://").removePrefix("http://").substringBefore('/')

    private fun encode(value: String): String =
        URLEncoder.encode(value, "UTF-8").replace("+", "%20")
}
