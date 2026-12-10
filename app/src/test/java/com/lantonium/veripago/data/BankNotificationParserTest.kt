package com.lantonium.veripago.data

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BankNotificationParserTest {
    @Test
    fun `parses Colombian and international grouped amounts as integer COP`() {
        assertEquals(1_234L, BankNotificationParser.parseCopAmount("1.234"))
        assertEquals(1_234L, BankNotificationParser.parseCopAmount("1,234"))
        assertEquals(1_234L, BankNotificationParser.parseCopAmount("1.234,56"))
        assertEquals(1_234L, BankNotificationParser.parseCopAmount("1,234.56"))
        assertEquals(250_000L, BankNotificationParser.parseCopAmount("$ 250.000 COP"))
    }

    @Test
    fun `rejects empty zero and nonnumeric amounts`() {
        assertNull(BankNotificationParser.parseCopAmount(""))
        assertNull(BankNotificationParser.parseCopAmount("abc"))
        assertNull(BankNotificationParser.parseCopAmount("0"))
        assertNull(BankNotificationParser.parseCopAmount("0,00"))
    }

    @Test
    fun `parses amount and sender using the active bank rule`() {
        val parsed = BankNotificationParser.parse(
            "Transferencia de Juan Pérez por $ 1.234,00 recibida",
            rule(),
        )

        assertEquals(1_234L, parsed?.amount)
        assertEquals("Juan Pérez", parsed?.sender)
    }

    @Test
    fun `selects a later active rule when earlier rule for same package does not parse`() {
        val notification = "Transferencia recibida de Ana Pérez por $ 75.000"
        val staleFormat = rule().copy(
            ruleId = "nequi-old-format",
            amountRegex = "(?i)valor abonado:\\s*([\\d.,]+)",
            senderRegex = "",
        )
        val currentFormat = rule().copy(
            ruleId = "nequi-current-format",
            amountRegex = "(?i)por\\s*\\$\\s*([\\d.,]+)",
            senderRegex = "(?i)de\\s+([\\p{L} ]+?)\\s+por",
        )

        assertSame(
            currentFormat,
            BankNotificationParser.matchingRule(notification, "com.nequi", listOf(staleFormat, currentFormat)),
        )
    }

    @Test
    fun `rule selection ignores inactive and different package rules`() {
        val notification = "Transferencia recibida de Ana Pérez por $ 75.000"
        val matchingRegexOtherPackage = rule().copy(
            ruleId = "other-wallet",
            androidPackage = "com.other.wallet",
            amountRegex = "(?i)por\\s*\\$\\s*([\\d.,]+)",
        )
        val inactiveMatchingRegex = matchingRegexOtherPackage.copy(
            ruleId = "inactive-nequi",
            androidPackage = "com.nequi",
            isActive = false,
        )

        assertNull(
            BankNotificationParser.matchingRule(
                notification,
                "com.nequi",
                listOf(matchingRegexOtherPackage, inactiveMatchingRegex),
            ),
        )
    }

    @Test
    fun `invalid or unmatched notification rules do not crash parsing`() {
        assertNull(BankNotificationParser.parse("sin monto", rule()))
        assertNull(BankNotificationParser.parse("$ 1.000", rule().copy(amountRegex = "[")))
    }

    @Test
    fun `recognizes real DaviPlata confirmation without inventing an amount`() {
        val daviplata = rule().copy(
            ruleId = "daviplata",
            walletName = BankParserRuleConfig.DAVIPLATA,
            androidPackage = BankParserRuleConfig.DAVIPLATA_PACKAGE,
        )
        val text = "DaviPlata · Transaccion exitosa: Recibiste Plata de otra entidad usando Llaves, consulta el detalle de tus movimientos desde el app DaviPlata."

        assertSame(
            daviplata,
            BankNotificationParser.matchingReviewRule(text, BankParserRuleConfig.DAVIPLATA_PACKAGE, listOf(daviplata)),
        )
        assertNull(BankNotificationParser.parse(text, daviplata))
        assertNull(
            BankNotificationParser.matchingReviewRule(
                "Compra exitosa con Tarjeta Nequi",
                BankParserRuleConfig.NEQUI_PACKAGE,
                listOf(rule()),
            ),
        )
    }

    @Test
    fun `review hash is stable for the same unpriced notification`() {
        val first = BankNotificationParser.reviewHash("com.davivienda.daviplataapp", 123_456L, "Transacción exitosa")
        val retry = BankNotificationParser.reviewHash("com.davivienda.daviplataapp", 123_456L, "Transaccion exitosa")
        val next = BankNotificationParser.reviewHash("com.davivienda.daviplataapp", 123_457L, "Transacción exitosa")

        assertEquals(first, retry)
        assertNotEquals(first, next)
    }

    @Test
    fun `idempotency keeps exact callbacks stable without merging nearby transfers`() {
        val first = BankNotificationParser.idempotencyHash("com.nequi", 50_000, 100_000, "Ana Pérez")
        val retry = BankNotificationParser.idempotencyHash("com.nequi", 50_000, 100_000, "Ana Perez")
        val nextTransfer = BankNotificationParser.idempotencyHash("com.nequi", 50_000, 101_000, "Ana Pérez")

        assertEquals(first, retry)
        assertNotEquals(first, nextTransfer)
        assertEquals(64, first.length)
        assertTrue(first.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun `normalizes accents and punctuation in sender names`() {
        assertEquals("maria jose nunez", BankNotificationParser.normalizeName("María-José Núñez"))
    }

    @Test
    fun `reconciler requires a unique confident sender match`() {
        val older = order("older", "Carlos Gómez", 100)
        val matching = order("matching", "Ana Pérez", 200)

        assertSame(matching, OrderReconciler.bestMatch(listOf(older, matching), "Ana Perez"))
        assertNull(OrderReconciler.bestMatch(listOf(matching, older), ""))
        assertNull(OrderReconciler.bestMatch(listOf(matching, older), "Persona sin relación"))
        assertNull(OrderReconciler.bestMatch(emptyList(), "Ana Perez"))
    }

    @Test
    fun `reconciler leaves equally plausible orders unmatched`() {
        val first = order("first", "Ana Pérez", 100)
        val second = order("second", "Ana Perez", 200)

        assertNull(OrderReconciler.bestMatch(listOf(first, second), "Ana Perez"))
    }

    private fun rule() = BankRuleEntity(
        ruleId = "nequi",
        walletName = "Nequi",
        androidPackage = "com.nequi",
        amountRegex = """\$\s*([\d.,]+)""",
        senderRegex = """(?i)de\s+([\p{L} ]+?)\s+por""",
        isActive = true,
        updatedAt = 0,
    )

    private fun order(id: String, customer: String, createdAt: Long) = OrderEntity(
        orderId = id,
        orderCode = id,
        merchantId = "merchant",
        customerUid = null,
        customerName = customer,
        customerPhone = "",
        itemsJson = "[]",
        totalAmount = 50_000,
        checkoutChannel = "WEB_IN_SITU_QR",
        paymentStatus = "PENDING",
        deliveryStatus = "PENDING_DELIVERY",
        matchedNotificationId = null,
        createdAt = createdAt,
        updatedAt = createdAt,
    )
}
