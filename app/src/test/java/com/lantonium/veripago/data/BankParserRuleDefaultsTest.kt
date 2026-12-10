package com.lantonium.veripago.data

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class BankParserRuleDefaultsTest {
    private val rules = BankParserRuleDefaults.builtInRules(now = 1L)

    @Test
    fun `parses real Nequi incoming push notifications`() {
        val breBSender = BankNotificationParser.parse(
            "Te enviaron plata por Bre-B · Te enviaron $120.000. Entra a tu app y revisa tu saldo.",
            matchingRule(
                "Te enviaron plata por Bre-B · Te enviaron $120.000. Entra a tu app y revisa tu saldo.",
                BankParserRuleConfig.NEQUI_PACKAGE,
            )!!,
        )
        val namedSender = BankNotificationParser.parse(
            "Envío · PAULA CORREA te envió 8000, ¡lo mejor!",
            matchingRule("Envío · PAULA CORREA te envió 8000, ¡lo mejor!", BankParserRuleConfig.NEQUI_PACKAGE)!!,
        )

        assertEquals(120_000L, breBSender?.amount)
        assertEquals(8_000L, namedSender?.amount)
        assertEquals("PAULA CORREA", namedSender?.sender)
    }

    @Test
    fun `does not announce Nequi purchases or outgoing transfers as income`() {
        assertEquals(
            null,
            matchingRule(
                "Envío de plata exitoso · Te contamos que el envío de plata por $3.300 fue exitoso.",
                BankParserRuleConfig.NEQUI_PACKAGE,
            ),
        )
        assertEquals(
            null,
            matchingRule(
                "Compra exitosa con Tarjeta Nequi · Pagaste 79.300,00 en RAPPI COLOMBIA",
                BankParserRuleConfig.NEQUI_PACKAGE,
            ),
        )
    }

    @Test
    fun `provides a conservative Daviplata incoming rule with the installed package`() {
        val text = "DaviPlata · Recibiste un pago por $ 23.500,00 de Juan Carlos Rojas"
        val rule = matchingRule(text, BankParserRuleConfig.DAVIPLATA_PACKAGE)!!
        val parsed = BankNotificationParser.parse(text, rule)

        assertNotNull(rule)
        assertEquals(BankParserRuleConfig.DAVIPLATA_PACKAGE, rule.androidPackage)
        assertEquals(23_500L, parsed?.amount)
        assertEquals("Juan Carlos Rojas", parsed?.sender)
    }

    private fun matchingRule(text: String, packageName: String): BankRuleEntity? =
        BankNotificationParser.matchingRule(text, packageName, rules)
}
