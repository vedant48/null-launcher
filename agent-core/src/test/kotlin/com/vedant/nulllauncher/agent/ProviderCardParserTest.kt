package com.vedant.nulllauncher.agent

import com.vedant.nulllauncher.agent.provider.ProviderCardParser
import com.vedant.nulllauncher.core.model.ActionConfirmCard
import com.vedant.nulllauncher.core.model.ActionKind
import com.vedant.nulllauncher.core.model.ComparisonCard
import com.vedant.nulllauncher.core.model.RiskLevel
import com.vedant.nulllauncher.core.model.SummaryCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderCardParserTest {

    @Test
    fun `parses a summary card`() {
        val raw = """
            {"cards":[{"type":"summary","id":"c1","headline":"Flights","body":"Two options","bullets":["6am","9pm"],"source":"test"}]}
        """.trimIndent()
        val cards = ProviderCardParser.parse(raw)
        assertEquals(1, cards.size)
        val card = cards.first() as SummaryCard
        assertEquals("Flights", card.headline)
        assertEquals(listOf("6am", "9pm"), card.bullets)
    }

    @Test
    fun `parses a fenced comparison card`() {
        val raw = """
            ```json
            {"cards":[{"type":"comparison","id":"c2","headline":"Pick one","options":["A","B"],"rows":[{"label":"Price","values":["100","200"]}],"recommendation":"A"}]}
            ```
        """.trimIndent()
        val card = ProviderCardParser.parse(raw).first() as ComparisonCard
        assertEquals(listOf("A", "B"), card.options)
        assertEquals("A", card.recommendation)
    }

    @Test
    fun `parses a bare card object`() {
        val raw = """
            {"type":"action_confirm","id":"c3","headline":"Pay","detail":"450 to a merchant","action":{"kind":"DEEP_LINK","label":"UPI","target":"upi://pay?pa=shop@upi&am=450&cu=INR","risk":"HIGH"}}
        """.trimIndent()
        val card = ProviderCardParser.parse(raw).first() as ActionConfirmCard
        assertEquals(ActionKind.DEEP_LINK, card.action.kind)
        assertEquals(RiskLevel.HIGH, card.action.risk)
    }

    @Test
    fun `unknown card type is dropped`() {
        val raw = """{"cards":[{"type":"video","id":"c4","headline":"nope"}]}"""
        assertTrue(ProviderCardParser.parse(raw).isEmpty())
    }

    @Test
    fun `garbage is dropped`() {
        assertTrue(ProviderCardParser.parse("not json at all").isEmpty())
    }
}
