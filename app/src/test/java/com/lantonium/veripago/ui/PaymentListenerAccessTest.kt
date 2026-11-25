package com.lantonium.veripago.ui

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PaymentListenerAccessTest {
    private val packageName = "com.lantonium.veripago"

    @Test
    fun `recognizes exact app service in enabled listener list`() {
        assertTrue(hasPaymentListenerAccess("com.android/.Listener:$packageName/.service.PaymentNotificationListenerService", packageName))
    }

    @Test
    fun `does not match package prefixes or unrelated services`() {
        assertFalse(hasPaymentListenerAccess("com.lantonium.veripago.preview/.Listener", packageName))
        assertFalse(hasPaymentListenerAccess("com.android/.Listener:com.other/.Listener", packageName))
    }

    @Test
    fun `empty malformed and blank package values are denied`() {
        assertFalse(hasPaymentListenerAccess(null, packageName))
        assertFalse(hasPaymentListenerAccess("", packageName))
        assertFalse(hasPaymentListenerAccess("$packageName", packageName))
        assertFalse(hasPaymentListenerAccess("$packageName/", packageName))
        assertFalse(hasPaymentListenerAccess("$packageName/.Listener", ""))
    }
}
