package com.lantonium.veripago.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.lantonium.veripago.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class PaymentMonitorService : Service() {
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val requestedDuration = intent?.getIntExtra(EXTRA_DURATION_SECONDS, DURATION_CONTINUOUS)
            ?: DURATION_CONTINUOUS
        startForeground(NOTIFICATION_ID, buildNotification())
        _isSessionActive.value = true
        _sessionStartedAt.value = System.currentTimeMillis()
        _sessionDurationSeconds.value = requestedDuration.takeIf { it > 0 }
        handler.removeCallbacksAndMessages(null)
        if (requestedDuration > 0) {
            handler.postDelayed({ stopSession() }, requestedDuration * 1_000L)
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        clearSessionState()
        stopForeground(STOP_FOREGROUND_REMOVE)
        getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
        super.onDestroy()
    }

    private fun stopSession() {
        handler.removeCallbacksAndMessages(null)
        clearSessionState()
        stopForeground(STOP_FOREGROUND_REMOVE)
        getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
        stopSelf()
    }

    private fun clearSessionState() {
        _isSessionActive.value = false
        _sessionStartedAt.value = 0L
        _sessionDurationSeconds.value = null
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Escucha de pagos", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Mantiene activa la confirmación de transferencias recibidas"
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_stat_veripago)
        .setContentTitle("VeriPago está escuchando pagos")
        .setContentText("Te avisaremos cuando llegue una transferencia compatible.")
        .setOngoing(true)
        .setCategory(NotificationCompat.CATEGORY_SERVICE)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .build()

    companion object {
        const val CHANNEL_ID = "veripago_payment_listener"
        const val NOTIFICATION_ID = 4101
        private const val DURATION_CONTINUOUS = -1
        private const val EXTRA_DURATION_SECONDS = "listen_duration_seconds"

        private val _isSessionActive = MutableStateFlow(false)
        val isSessionActive = _isSessionActive.asStateFlow()
        private val _sessionStartedAt = MutableStateFlow(0L)
        val sessionStartedAt = _sessionStartedAt.asStateFlow()
        private val _sessionDurationSeconds = MutableStateFlow<Int?>(null)
        val sessionDurationSeconds = _sessionDurationSeconds.asStateFlow()

        fun start(context: android.content.Context, durationSeconds: Int?) {
            val intent = Intent(context, PaymentMonitorService::class.java)
                .putExtra(EXTRA_DURATION_SECONDS, durationSeconds ?: DURATION_CONTINUOUS)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: android.content.Context) {
            context.stopService(Intent(context, PaymentMonitorService::class.java))
            _isSessionActive.value = false
            _sessionStartedAt.value = 0L
            _sessionDurationSeconds.value = null
        }
    }
}
