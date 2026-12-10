package com.lantonium.veripago.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class WhatsappDisplayTest {
    @Test
    fun colombianNumbersAreDisplayedWithoutSpaces() {
        assertEquals("3209185011", formatColombianWhatsappNumber("320 918 50 11"))
        assertEquals("3209185011", formatColombianWhatsappNumber("+57 320 918 50 11"))
        assertEquals("3209185011", formatColombianWhatsappNumber("573209185011"))
    }

    @Test
    fun phoneInputLosesSeparatorsAndCountryPrefix() {
        assertEquals("3209185011", sanitizeColombianWhatsappInput("320 918 50 11"))
        assertEquals("3209185011", sanitizeColombianWhatsappInput("+57 (320) 918-5011"))
        assertEquals("32091", sanitizeColombianWhatsappInput("320-91"))
    }
}
