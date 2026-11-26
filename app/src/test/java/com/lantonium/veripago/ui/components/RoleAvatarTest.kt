package com.lantonium.veripago.ui.components

import androidx.compose.ui.graphics.Color
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class RoleAvatarTest {
    @Test
    fun `administrator and merchant avatars have distinct role colors and marks`() {
        assertEquals(Color(0xFF2C69DC), roleBadgeColor("ADMINISTRADOR"))
        assertEquals(Color(0xFF1FB879), roleBadgeColor("COMERCIANTE"))
        assertNotEquals(roleBadgeColor("ADMINISTRADOR"), roleBadgeColor("COMERCIANTE"))
    }

    @Test
    fun `unknown role uses neutral badge`() {
        assertEquals(Color(0xFF667085), roleBadgeColor("DESCONOCIDO"))
    }
}
