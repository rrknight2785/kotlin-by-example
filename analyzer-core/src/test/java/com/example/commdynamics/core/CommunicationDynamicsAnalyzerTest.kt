package com.example.commdynamics.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommunicationDynamicsAnalyzerTest {

    private val analyzer = CommunicationDynamicsAnalyzer()

    @Test
    fun `parser creates events from speaker prefixed lines`() {
        val input = """
            A: Can we talk?
            B: k
            A: That felt dismissive.
        """.trimIndent()

        val events = ConversationParser.parseThread(input)

        assertEquals(3, events.size)
        assertEquals("A", events.first().senderId)
        assertEquals("k", events[1].rawText)
    }

    @Test
    fun `analyzer marks short shutdown replies as avoidant`() {
        val report = analyzer.analyze(
            listOf(
                MessageEvent("1", "A", 1, "Can we talk?"),
                MessageEvent("2", "B", 2, "K."),
                MessageEvent("3", "A", 3, "Please don't shut me out.")
            )
        )

        assertTrue(report.messageSignals.getValue("2").avoidance.value >= 0.7)
        assertTrue(report.dynamics.stonewalling.value > 0.0)
    }

    @Test
    fun `guardrails block diagnostic language`() {
        val result = Guardrails.apply("This person is a narcissist and proves they are a liar")

        assertTrue(result.contains("[blocked-term]"))
        assertTrue(!result.contains("narcissist", ignoreCase = true))
    }
}
