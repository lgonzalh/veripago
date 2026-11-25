package com.lantonium.veripago.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class VoiceAnnouncementGateTest {
    @Test
    fun `verified payments wait in order until text to speech is ready`() {
        val gate = VoiceAnnouncementGate()
        val first = PaymentAnnouncement(7_500, "Ana")
        val second = PaymentAnnouncement(12_000, "Luis")

        assertTrue(gate.submit(first).isEmpty())
        assertTrue(gate.submit(second).isEmpty())
        assertEquals(listOf(first, second), gate.markReady())
    }

    @Test
    fun `payments arriving after initialization are announced immediately`() {
        val gate = VoiceAnnouncementGate()
        gate.markReady()
        val next = PaymentAnnouncement(25_000, "Marta")

        assertEquals(listOf(next), gate.submit(next))
    }

    @Test
    fun `reset clears queued announcements when the speech engine closes`() {
        val gate = VoiceAnnouncementGate()
        val queued = PaymentAnnouncement(5_000, "Pedro")
        gate.submit(queued)
        gate.reset()

        assertTrue(gate.markReady().isEmpty())
    }
}
