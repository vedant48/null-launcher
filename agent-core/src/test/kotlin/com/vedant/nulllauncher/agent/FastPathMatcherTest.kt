package com.vedant.nulllauncher.agent

import com.vedant.nulllauncher.agent.router.FastPathMatch
import com.vedant.nulllauncher.agent.router.FastPathMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FastPathMatcherTest {

    private val matcher = FastPathMatcher()

    @Test
    fun `open app is an app launch`() {
        val match = matcher.match("open Spotify")
        assertTrue(match is FastPathMatch.OpenApp)
        assertEquals("Spotify", (match as FastPathMatch.OpenApp).appName)
    }

    @Test
    fun `open a domain is a link not an app`() {
        val match = matcher.match("open youtube.com")
        assertTrue(match is FastPathMatch.OpenLink)
        assertEquals("https://youtube.com", (match as FastPathMatch.OpenLink).uri)
    }

    @Test
    fun `directions build a maps link`() {
        val match = matcher.match("directions to Indiranagar")
        assertTrue(match is FastPathMatch.OpenLink)
        val uri = (match as FastPathMatch.OpenLink).uri
        assertTrue(uri.startsWith("https://www.google.com/maps/dir/?api=1&destination="))
        assertTrue(uri.endsWith("Indiranagar"))
    }

    @Test
    fun `play on spotify goes to spotify`() {
        val match = matcher.match("play lofi beats on spotify")
        assertTrue(match is FastPathMatch.OpenLink)
        assertTrue((match as FastPathMatch.OpenLink).uri.startsWith("https://open.spotify.com/search/"))
    }

    @Test
    fun `play without a service goes to youtube`() {
        val match = matcher.match("play lofi beats")
        assertTrue(match is FastPathMatch.OpenLink)
        assertTrue((match as FastPathMatch.OpenLink).uri.startsWith("https://www.youtube.com/results?search_query="))
    }

    @Test
    fun `search becomes a web search`() {
        val match = matcher.match("search kotlin flows")
        assertTrue(match is FastPathMatch.WebSearch)
        assertEquals("kotlin flows", (match as FastPathMatch.WebSearch).query)
    }

    @Test
    fun `a bare domain is a link`() {
        val match = matcher.match("news.ycombinator.com")
        assertTrue(match is FastPathMatch.OpenLink)
    }

    @Test
    fun `a question is left for the model`() {
        assertEquals(null, matcher.match("why is my build failing"))
    }

    @Test
    fun `spaces are encoded in links`() {
        val match = matcher.match("search how to write kotlin")
        val query = (match as FastPathMatch.WebSearch).query
        assertEquals("how to write kotlin", query)
    }
}
