package com.lantonium.veripago.util

internal fun buildPaymentWhatsAppMessage(title: String, total: String, paymentUrl: String, merchantPhone: String): String {
    val merchantDigits = merchantPhone.filter(Char::isDigit)
    require(merchantDigits.length in 11..15) { "Guarda un WhatsApp válido del comercio antes de compartir el cobro." }
    return "Hola, completa tu pedido de $title. Total: $total. $paymentUrl\n" +
        "Contacto del comercio por WhatsApp: https://wa.me/$merchantDigits"
}
