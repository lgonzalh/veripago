package com.lantonium.veripago.service

import android.content.Context
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.text.NumberFormat
import java.util.Locale

enum class VoiceTestState { INITIALIZING, READY, SPEAKING, COMPLETED, ERROR }

internal fun voiceTestStatusMessage(state: VoiceTestState): String = when (state) {
    VoiceTestState.INITIALIZING -> "Preparando la voz…"
    VoiceTestState.READY -> "Voz lista."
    VoiceTestState.SPEAKING -> "Reproduciendo el mensaje de prueba…"
    VoiceTestState.COMPLETED -> "Prueba de voz finalizada."
    VoiceTestState.ERROR -> "No se pudo reproducir. Revisa el motor de voz y el volumen del teléfono."
}

class VoiceConfirmationEngine(
    context: Context,
    private val onTestStateChanged: (VoiceTestState) -> Unit = {},
) : TextToSpeech.OnInitListener {
    private val locale = Locale("es", "CO")
    private val numberFormat = NumberFormat.getIntegerInstance(locale)
    private val engine = TextToSpeech(context.applicationContext, this)
    private val lifecycleLock = Any()
    private val announcementGate = VoiceAnnouncementGate()
    private val mainHandler = Handler(Looper.getMainLooper())
    @Volatile private var ready = false
    private var testPending = false
    private var released = false
    private var initializationFailed = false
    private var testUtteranceId: String? = null
    @Volatile private var testCallbackReceived = false

    init {
        notifyTestState(VoiceTestState.INITIALIZING)
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                if (utteranceId == testUtteranceId) notifyTestState(VoiceTestState.SPEAKING)
            if (utteranceId == testUtteranceId) testCallbackReceived = true
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId == testUtteranceId) {
                    testCallbackReceived = true
                    notifyTestState(VoiceTestState.COMPLETED)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                if (utteranceId == testUtteranceId) {
                    testCallbackReceived = true
                    notifyTestState(VoiceTestState.ERROR)
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                if (utteranceId == testUtteranceId) {
                    testCallbackReceived = true
                    notifyTestState(VoiceTestState.ERROR)
                }
            }
        })
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            synchronized(lifecycleLock) { ready = false; testPending = false; initializationFailed = true }
            notifyTestState(VoiceTestState.ERROR)
            return
        }
        val requestedLanguage = runCatching { engine.setLanguage(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        val languageReady = requestedLanguage >= TextToSpeech.LANG_AVAILABLE ||
            runCatching { engine.setLanguage(Locale("es")) >= TextToSpeech.LANG_AVAILABLE }.getOrDefault(false)
        if (!languageReady) {
            synchronized(lifecycleLock) { ready = false; testPending = false; initializationFailed = true }
            notifyTestState(VoiceTestState.ERROR)
            return
        }
        runCatching {
            engine.setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build())
        }.onFailure {
            synchronized(lifecycleLock) { ready = false; testPending = false; initializationFailed = true }
            notifyTestState(VoiceTestState.ERROR)
            return
        }
        val shouldPlayTest = synchronized(lifecycleLock) {
            if (released) return
            ready = true
            testPending.also { testPending = false }
        }
        notifyTestState(VoiceTestState.READY)
        announcementGate.markReady().forEach(::speakPaymentAnnouncement)
        if (shouldPlayTest) speakTestAnnouncement()
    }

    fun announce(amount: Long, customerName: String) {
        announcementGate.submit(PaymentAnnouncement(amount, customerName)).forEach(::speakPaymentAnnouncement)
    }

    private fun speakPaymentAnnouncement(announcement: PaymentAnnouncement) {
        if (!ready) return
        val recipient = announcement.customerName.trim()
        val text = if (recipient.isBlank()) {
            "VeriPago: recibiste ${numberFormat.format(announcement.amount)} pesos"
        } else {
            "VeriPago: recibiste ${numberFormat.format(announcement.amount)} pesos, pedido de $recipient"
        }
        engine.speak(text, TextToSpeech.QUEUE_ADD, null, "payment-${System.nanoTime()}")
    }

    fun announceTest() {
        val speakNow = synchronized(lifecycleLock) {
            if (released) false
            else if (initializationFailed) false
            else if (ready) true else {
                testPending = true
                false
            }
        }
        if (!speakNow) notifyTestState(if (initializationFailed || released) VoiceTestState.ERROR else VoiceTestState.INITIALIZING)
        if (speakNow) speakTestAnnouncement()
    }

    private fun speakTestAnnouncement() {
        if (!ready) return
        val text = "VeriPago. Esta es una prueba de voz. El pago de cincuenta mil pesos fue verificado. Esta simulación no corresponde a un pago real."
        val utteranceId = "voice-test-${System.nanoTime()}"
        testUtteranceId = utteranceId
        testCallbackReceived = false
        val result = runCatching { engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId) }
            .getOrDefault(TextToSpeech.ERROR)
        if (result == TextToSpeech.ERROR) {
            testCallbackReceived = true
            notifyTestState(VoiceTestState.ERROR)
        } else {
            notifyTestState(VoiceTestState.SPEAKING)
            mainHandler.postDelayed({
                if (testUtteranceId == utteranceId && !testCallbackReceived) notifyTestState(VoiceTestState.ERROR)
            }, 12_000L)
        }
    }

    fun release() {
        synchronized(lifecycleLock) {
            released = true
            ready = false
            testPending = false
        }
        announcementGate.reset()
        engine.stop()
        engine.shutdown()
    }

    private fun notifyTestState(state: VoiceTestState) {
        mainHandler.post { if (!released) onTestStateChanged(state) }
    }
}
