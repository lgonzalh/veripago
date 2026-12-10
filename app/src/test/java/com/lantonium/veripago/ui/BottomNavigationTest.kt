package com.lantonium.veripago.ui

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class BottomNavigationTest {
    @Test
    fun `merchant navigation uses the production order`() {
        assertEquals(
            listOf(
                "inicio" to "Cobrar",
                "pedidos" to "Pedidos",
                "estado" to "Escuchar",
                "catalogo" to "Productos",
                "perfil" to "Perfil",
            ),
            bottomNavigationEntries("COMERCIANTE"),
        )
    }

    @Test
    fun `administrator navigation remains unchanged`() {
        assertEquals(
            listOf(
                "inicio" to "Resumen",
                "reglas" to "Reglas",
                "usuarios" to "Usuarios",
                "plataforma" to "Plataforma",
            ),
            bottomNavigationEntries("ADMINISTRADOR"),
        )
    }
}
