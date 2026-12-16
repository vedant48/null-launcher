package com.vedant.nulllauncher.agent.link

import java.net.URI

/**
 * Which installed app a link belongs to, in preference order. The executor
 * walks the list and falls back to the browser when none of them is installed.
 */
object DeepLinkCatalog {

    data class Route(val label: String, val packages: List<String>)

    private data class Rule(
        val hosts: Set<String> = emptySet(),
        val schemes: Set<String> = emptySet(),
        val route: Route,
    )

    private val rules = listOf(
        Rule(
            hosts = setOf("youtube.com", "m.youtube.com", "youtu.be"),
            route = Route("YouTube", listOf("com.google.android.youtube")),
        ),
        Rule(
            hosts = setOf("open.spotify.com", "spotify.com"),
            route = Route("Spotify", listOf("com.spotify.music")),
        ),
        Rule(
            hosts = setOf("google.com", "maps.google.com", "maps.app.goo.gl", "goo.gl"),
            route = Route("Maps", listOf("com.google.android.apps.maps")),
        ),
        Rule(
            hosts = setOf("wa.me", "api.whatsapp.com", "web.whatsapp.com"),
            route = Route("WhatsApp", listOf("com.whatsapp")),
        ),
        Rule(
            hosts = setOf("instagram.com"),
            route = Route("Instagram", listOf("com.instagram.android")),
        ),
        Rule(
            hosts = setOf("x.com", "twitter.com"),
            route = Route("X", listOf("com.twitter.android")),
        ),
        Rule(
            schemes = setOf("upi"),
            route = Route(
                "UPI",
                listOf(
                    "com.google.android.apps.nbu.paisa.user",
                    "com.phonepe.app",
                    "net.one97.paytm",
                    "in.org.npci.upiapp",
                    "com.dreamplug.androidapp",
                ),
            ),
        ),
    )

    fun route(uri: String): Route? {
        val parsed = runCatching { URI(uri) }.getOrNull() ?: return null
        val scheme = parsed.scheme?.lowercase()
        val host = parsed.host?.lowercase()?.removePrefix("www.")
        return rules.firstOrNull { rule ->
            (scheme != null && scheme in rule.schemes) ||
                (host != null && rule.hosts.any { it.removePrefix("www.") == host })
        }?.route
    }
}
