package com.lantonium.veripago.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ListenModeTest {
    @Test
    fun timedSessionCountsDownToZero() {
        val startedAt = 1_000_000L
        assertEquals(40, listenRemainingSeconds(startedAt, startedAt))
        assertEquals(25, listenRemainingSeconds(startedAt, startedAt + 15_000L))
        assertEquals(0, listenRemainingSeconds(startedAt, startedAt + 40_000L))
        assertEquals(0, listenRemainingSeconds(startedAt, startedAt + 90_000L))
    }

    @Test
    fun onlyNequiAndDaviPlataNotificationsBelongToTheSession() {
        assertTrue(isWalletNotificationPackage("com.nequi.MobileApp"))
        assertTrue(isWalletNotificationPackage("com.davivienda.daviplataapp"))
        assertFalse(isWalletNotificationPackage("com.whatsapp"))
    }
}
