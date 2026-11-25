package com.lantonium.veripago.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WhatsAppShareMessageTest {
    @Test
    fun `payment message keeps customer routing separate and includes merchant contact link`() {
        val message = buildPaymentWhatsAppMessage(
            title = "Pedido rápido",
            total = "$ 7.500",
            paymentUrl = "https://veripago.example/pedido-1",
            merchantPhone = "+57 324 686 4991",
        )

        assertTrue(message.contains("https://wa.me/573246864991"))
        assertTrue(message.contains("https://veripago.example/pedido-1"))
        assertTrue(message.contains("$ 7.500"))
    }

    @Test
    fun `missing or malformed merchant contact is rejected`() {
        val error = assertThrows(IllegalArgumentException::class.java) {
            buildPaymentWhatsAppMessage("Pedido", "$ 1", "https://example.test", "324 686")
        }
        assertEquals("Guarda un WhatsApp válido del comercio antes de compartir el cobro.", error.message)
    }
}
