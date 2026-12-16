package com.vedant.nulllauncher.agent

import com.vedant.nulllauncher.agent.link.DeepLinkPolicy
import com.vedant.nulllauncher.agent.link.LinkDecision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepLinkPolicyTest {

    @Test
    fun `https is allowed`() {
        val decision = DeepLinkPolicy.validate("https://www.youtube.com/watch?v=1")
        assertTrue(decision is LinkDecision.Allowed)
    }

    @Test
    fun `bare domain is normalised`() {
        val decision = DeepLinkPolicy.validate("example.com/path")
        assertTrue(decision is LinkDecision.Allowed)
        assertEquals("https://example.com/path", (decision as LinkDecision.Allowed).uri)
    }

    @Test
    fun `javascript is rejected`() {
        val decision = DeepLinkPolicy.validate("javascript:alert(1)")
        assertTrue(decision is LinkDecision.Rejected)
    }

    @Test
    fun `file is rejected`() {
        assertTrue(DeepLinkPolicy.validate("file:///sdcard/secret") is LinkDecision.Rejected)
    }

    @Test
    fun `explicit intent is rejected`() {
        assertTrue(
            DeepLinkPolicy.validate("intent://scan/#Intent;scheme=zxing;end") is LinkDecision.Rejected,
        )
    }

    @Test
    fun `unknown scheme is rejected`() {
        assertTrue(DeepLinkPolicy.validate("ftp://example.com/file") is LinkDecision.Rejected)
    }

    @Test
    fun `upi needs a payee`() {
        assertTrue(DeepLinkPolicy.validate("upi://pay?am=450&cu=INR") is LinkDecision.Rejected)
        assertTrue(
            DeepLinkPolicy.validate("upi://pay?pa=someone@upi&am=450&cu=INR") is LinkDecision.Allowed,
        )
    }

    @Test
    fun `whitespace is rejected`() {
        assertTrue(DeepLinkPolicy.validate("https://example.com/a b") is LinkDecision.Rejected)
    }
}
