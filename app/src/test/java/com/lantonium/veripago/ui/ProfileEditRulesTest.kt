package com.lantonium.veripago.ui

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class ProfileEditRulesTest {
    @Test
    fun `accepts editable admin name and optional https photo`() {
        assertNull(validateProfileEdit(ProfileEditDraft(" Luis Gonzalez ", "")))
        assertNull(validateProfileEdit(ProfileEditDraft("Luis Gonzalez", "https://example.com/photo.png")))
    }

    @Test
    fun `rejects blank or unsafe values`() {
        assertEquals(
            "El nombre debe tener entre 2 y 80 caracteres.",
            validateProfileEdit(ProfileEditDraft(" ", "")),
        )
        assertEquals(
            "La foto debe usar una dirección HTTPS.",
            validateProfileEdit(ProfileEditDraft("Luis Gonzalez", "http://example.com/photo.png")),
        )
        assertEquals(
            "La dirección de la foto no puede contener espacios.",
            validateProfileEdit(ProfileEditDraft("Luis Gonzalez", "https://example.com/my photo.png")),
        )
    }

    @Test
    fun `normalizes surrounding whitespace before saving`() {
        assertEquals(
            ProfileEditDraft("Luis Gonzalez", "https://example.com/photo.png"),
            ProfileEditDraft("  Luis Gonzalez ", " https://example.com/photo.png ").normalized(),
        )
    }
}
