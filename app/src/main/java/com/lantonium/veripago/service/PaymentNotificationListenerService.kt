package com.lantonium.veripago.service

import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.content.ContextCompat
import com.lantonium.veripago.AppGraph
import com.lantonium.veripago.data.BankNotificationParser
import com.lantonium.veripago.data.BankParserRuleDefaults
import com.lantonium.veripago.data.FirebaseClients
import com.lantonium.veripago.data.PendingSyncScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class PaymentNotificationListenerService : NotificationListenerService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var voice: VoiceConfirmationEngine? = null

    override fun onListenerConnected() {
        super.onListenerConnected()
        voice = VoiceConfirmationEngine(this)
        runCatching {
            ContextCompat.startForegroundService(this, Intent(this, PaymentMonitorService::class.java))
        }
        serviceScope.launch {
            BankParserRuleDefaults.ensureInstalled(AppGraph.database)
            // Revisit notifications still visible in the shade so a real event received while
            // the listener was reconnecting is captured. Duplicate deliveries are idempotent.
            runCatching { activeNotifications }
                .getOrNull()
                .orEmpty()
                .forEach { captureNotification(it) }
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        serviceScope.launch { captureNotification(sbn) }
    }

    private suspend fun captureNotification(sbn: StatusBarNotification) {
        val user = FirebaseClients.auth?.currentUser ?: return
        val extras = sbn.notification.extras
        val text = listOfNotNull(
            extras.getCharSequence("android.title")?.toString(),
            extras.getCharSequence("android.text")?.toString(),
            extras.getCharSequence("android.bigText")?.toString(),
            extras.getCharSequence("android.subText")?.toString(),
        ).filter(String::isNotBlank).distinct().joinToString(" · ")
        if (text.isBlank()) return

        val rules = AppGraph.database.bankRuleDao().getActive()
        val maskedText = maskSensitiveText(text)
        val rule = BankNotificationParser.matchingRule(text, sbn.packageName, rules)
        if (rule != null) {
            val payment = AppGraph.payments.processCaptured(
                merchantId = user.uid,
                sourcePackage = sbn.packageName,
                maskedText = maskedText,
                text = text,
                rule = rule,
                receivedAt = sbn.postTime,
            ) ?: return
            PendingSyncScheduler.request(this)
            android.util.Log.i(
                "VeriPagoPayments",
                "Captured ${sbn.packageName} payment amount=${payment.amount} matched=${payment.match != null}",
            )
            voice?.announce(payment.amount, payment.sender)
        } else if (BankNotificationParser.matchingReviewRule(text, sbn.packageName, rules) != null) {
            val captured = AppGraph.payments.captureForReview(
                merchantId = user.uid,
                sourcePackage = sbn.packageName,
                maskedText = maskedText,
                receivedAt = sbn.postTime,
            )
            if (captured) PendingSyncScheduler.request(this)
        }
    }

    override fun onListenerDisconnected() {
        voice?.release()
        voice = null
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        voice?.release()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun maskSensitiveText(value: String): String {
        val labeled = Regex("(?i)(cuenta|celular|tel[eé]fono|llave|terminada en)\\s*[:#-]?\\s*[A-Z0-9*@._-]{4,}")
            .replace(value) { "${it.groupValues[1]} [dato oculto]" }
        return Regex("(?<!\\d)(?:\\+?57[ -]?)?(?:\\d[ -]?){10,}(?!\\d)").replace(labeled, "[dato oculto]").take(500)
    }
}
