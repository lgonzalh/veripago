package com.lantonium.veripago.service

internal data class PaymentAnnouncement(val amount: Long, val customerName: String)

/** Holds verified payment announcements until Android finishes initializing text to speech. */
internal class VoiceAnnouncementGate {
    private val lock = Any()
    private val pending = mutableListOf<PaymentAnnouncement>()
    private var ready = false

    fun submit(announcement: PaymentAnnouncement): List<PaymentAnnouncement> = synchronized(lock) {
        if (ready) listOf(announcement) else {
            pending += announcement
            emptyList()
        }
    }

    fun markReady(): List<PaymentAnnouncement> = synchronized(lock) {
        ready = true
        pending.toList().also { pending.clear() }
    }

    fun reset() = synchronized(lock) {
        ready = false
        pending.clear()
    }
}
