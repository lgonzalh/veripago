package com.lantonium.veripago.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class VoiceTestStateTest {
    @Test
    fun `voice test exposes initialization playback completion and failure states`() {
        assertEquals("Preparando la voz…", voiceTestStatusMessage(VoiceTestState.INITIALIZING))
        assertEquals("Voz lista.", voiceTestStatusMessage(VoiceTestState.READY))
        assertEquals("Reproduciendo el mensaje de prueba…", voiceTestStatusMessage(VoiceTestState.SPEAKING))
        assertEquals("Prueba de voz finalizada.", voiceTestStatusMessage(VoiceTestState.COMPLETED))
        assertEquals(
            "No se pudo reproducir. Revisa el motor de voz y el volumen del teléfono.",
            voiceTestStatusMessage(VoiceTestState.ERROR),
        )
    }
}
