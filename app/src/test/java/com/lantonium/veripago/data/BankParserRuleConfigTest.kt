package com.lantonium.veripago.data

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BankParserRuleConfigTest {
    @Test
    fun `wallet choices map to the real installed app package identifiers`() {
        assertEquals("com.nequi.MobileApp", BankParserRuleConfig.packageFor(BankParserRuleConfig.NEQUI))
        assertEquals("com.davivienda.daviplataapp", BankParserRuleConfig.packageFor(BankParserRuleConfig.DAVIPLATA))
        assertEquals(BankParserRuleConfig.NEQUI, BankParserRuleConfig.walletFor("legacy", "com.nequi.MobileApp"))
        assertEquals(BankParserRuleConfig.DAVIPLATA, BankParserRuleConfig.walletFor("legacy", "com.davivienda.daviplataapp"))
    }

    @Test
    fun `only Nequi and DaviPlata can be saved and regexes need parser capture groups`() {
        assertTrue(BankParserRuleConfig.validationError("Personalizada", "([0-9]+)", "") != null)
        assertTrue(BankParserRuleConfig.validationError("Nequi", "[0-9]+", "")!!.contains("grupo"))
        assertTrue(BankParserRuleConfig.validationError("Nequi", "([0-9]+)", "de\\s+Ana")!!.contains("grupo"))
        assertNull(BankParserRuleConfig.validationError("DaviPlata", "([0-9.,]+)", ""))
    }

    @Test
    fun `malformed and oversized regexes are rejected`() {
        assertTrue(BankParserRuleConfig.validationError("Nequi", "[", "")!!.contains("monto"))
        assertTrue(BankParserRuleConfig.validationError("Nequi", "([0-9]+)", "(" )!!.contains("remitente"))
        assertTrue(BankParserRuleConfig.validationError("Nequi", "x".repeat(513), "") != null)
    }

    @Test
    fun `package mapping rejects unknown wallet labels`() {
        val failure = runCatching { BankParserRuleConfig.packageFor("Personalizada") }.exceptionOrNull()
        assertTrue(failure is IllegalArgumentException)
        assertFalse(BankParserRuleConfig.walletNames.contains("Personalizada"))
    }
}
