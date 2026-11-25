package com.lantonium.veripago.data

import java.util.regex.Pattern

/** Canonical wallet choices and validation shared by the Android admin editor and repository. */
object BankParserRuleConfig {
    const val NEQUI = "Nequi"
    const val DAVIPLATA = "DaviPlata"

    const val NEQUI_PACKAGE = "com.nequi.MobileApp"
    const val DAVIPLATA_PACKAGE = "com.davivienda.daviplataapp"

    val walletNames = listOf(NEQUI, DAVIPLATA)

    fun packageFor(walletName: String): String = when (walletName) {
        NEQUI -> NEQUI_PACKAGE
        DAVIPLATA -> DAVIPLATA_PACKAGE
        else -> throw IllegalArgumentException("Selecciona Nequi o DaviPlata.")
    }

    fun walletFor(walletName: String, androidPackage: String): String? = when {
        walletName == NEQUI || androidPackage == NEQUI_PACKAGE -> NEQUI
        walletName == DAVIPLATA || androidPackage == DAVIPLATA_PACKAGE -> DAVIPLATA
        else -> null
    }

    /** Returns a user-facing validation error, or null when the rule can be stored. */
    fun validationError(walletName: String, amountRegex: String, senderRegex: String): String? {
        if (walletName !in walletNames) return "Selecciona Nequi o DaviPlata."
        if (amountRegex.isBlank()) return "Escribe la expresión que identifica el monto."
        if (amountRegex.length > MAX_REGEX_LENGTH || senderRegex.length > MAX_REGEX_LENGTH) {
            return "Cada expresión debe tener como máximo $MAX_REGEX_LENGTH caracteres."
        }
        val amountGroups = captureGroups(amountRegex)
            ?: return "La expresión del monto no es válida. Revisa paréntesis y símbolos."
        if (amountGroups < 1) return "La expresión del monto debe encerrar el valor en un grupo (…)."
        if (senderRegex.isNotBlank()) {
            val senderGroups = captureGroups(senderRegex)
                ?: return "La expresión del remitente no es válida. Revisa paréntesis y símbolos."
            if (senderGroups < 1) return "La expresión del remitente debe encerrar el nombre en un grupo (…)."
        }
        return null
    }

    fun requireValid(walletName: String, amountRegex: String, senderRegex: String) {
        validationError(walletName, amountRegex, senderRegex)?.let { throw IllegalArgumentException(it) }
    }

    private fun captureGroups(expression: String): Int? = try {
        Pattern.compile(expression).matcher("").groupCount()
    } catch (_: Exception) {
        null
    }

    private const val MAX_REGEX_LENGTH = 512
}
