package com.lantonium.veripago.ui

internal fun bottomNavigationEntries(role: String?): List<Pair<String, String>> = when (role) {
    "COMERCIANTE" -> listOf(
        "inicio" to "Cobrar",
        "pedidos" to "Pedidos",
        "estado" to "Escuchar",
        "catalogo" to "Productos",
        "perfil" to "Perfil",
    )
    "ADMINISTRADOR" -> listOf(
        "inicio" to "Resumen",
        "reglas" to "Reglas",
        "usuarios" to "Usuarios",
        "plataforma" to "Plataforma",
    )
    else -> emptyList()
}
