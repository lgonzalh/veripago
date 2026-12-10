package com.lantonium.veripago.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lantonium.veripago.AppGraph
import com.lantonium.veripago.R
import com.lantonium.veripago.data.BankParserRuleConfig
import com.lantonium.veripago.data.CapturedNotificationEntity
import com.lantonium.veripago.service.PaymentMonitorService
import com.lantonium.veripago.ui.components.AppButton
import com.lantonium.veripago.ui.components.AppCard
import com.lantonium.veripago.ui.components.AppOutlinedButton
import com.lantonium.veripago.ui.components.AppSegmentedSelector
import com.lantonium.veripago.ui.components.SegmentOption
import com.lantonium.veripago.ui.theme.DesignTokens
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

private const val BLUE = 0xFF2C69DC
private val ListenNavy = Color(0xFF071A32)
private val ListenMuted = Color(0xFF64748A)

@Composable
internal fun ListenScreen(
    isDemo: Boolean,
    allowed: Boolean,
    onOpenSettings: () -> Boolean,
) {
    val context = LocalContext.current
    val captures by remember { AppGraph.database.notificationDao().observeAll() }
        .collectAsState(initial = emptyList())
    val serviceSessionActive by PaymentMonitorService.isSessionActive.collectAsState()
    val serviceStartedAt by PaymentMonitorService.sessionStartedAt.collectAsState()
    val serviceDurationSeconds by PaymentMonitorService.sessionDurationSeconds.collectAsState()
    var modeKey by rememberSaveable { mutableStateOf(ListenMode.TIMED.name) }
    var sessionStartedAt by rememberSaveable { mutableLongStateOf(0L) }
    var remaining by rememberSaveable { mutableIntStateOf(LISTEN_SESSION_SECONDS) }
    var settingsError by rememberSaveable { mutableStateOf(false) }
    val mode = ListenMode.valueOf(modeKey)
    val listening = serviceSessionActive
    val sessionCapture = captures.firstOrNull {
        sessionStartedAt > 0L &&
            it.receivedAt >= sessionStartedAt &&
            isWalletNotificationPackage(it.sourcePackage)
    }
    val latestWalletCapture = captures.firstOrNull { isWalletNotificationPackage(it.sourcePackage) }

    LaunchedEffect(serviceSessionActive, serviceStartedAt, serviceDurationSeconds) {
        if (serviceSessionActive) {
            sessionStartedAt = serviceStartedAt
            modeKey = if (serviceDurationSeconds == null) ListenMode.CONTINUOUS.name else ListenMode.TIMED.name
            remaining = serviceDurationSeconds ?: LISTEN_SESSION_SECONDS
        }
    }

    LaunchedEffect(listening, mode, sessionStartedAt) {
        if (!listening || mode != ListenMode.TIMED) return@LaunchedEffect
        while (true) {
            remaining = listenRemainingSeconds(sessionStartedAt, System.currentTimeMillis())
            if (remaining <= 0) {
                PaymentMonitorService.stop(context)
                break
            }
            delay(250)
        }
    }

    LaunchedEffect(sessionCapture?.id, listening, mode) {
        if (mode == ListenMode.TIMED && listening && sessionCapture != null) {
            PaymentMonitorService.stop(context)
        }
    }

    val transition = rememberInfiniteTransition(label = "listen-rings")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_650, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "listen-ring-progress",
    )
    val stateTitle = when {
        isDemo -> "Escucha disponible con una cuenta real"
        !allowed -> "Falta permiso de notificaciones"
        listening && mode == ListenMode.TIMED -> "Escuchando · ${remaining}s"
        listening -> "Escucha continua"
        sessionCapture != null -> "Confirmación capturada"
        else -> "Escucha pagos de Nequi o DaviPlata"
    }
    val stateDetail = when {
        isDemo -> "La demostración no simula una confirmación bancaria."
        !allowed -> "Activa el acceso para que VeriPago pueda leer las PUSH de pago."
        listening && mode == ListenMode.TIMED -> "Mantén la app abierta; finaliza automáticamente a los 40 segundos."
        listening -> "Pulsa para detener"
        sessionCapture != null -> "Esta captura proviene de una notificación PUSH real."
        else -> "Toca el botón y espera la notificación de tu billetera."
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("ESCUCHA DE PAGOS", color = Color(BLUE), fontWeight = FontWeight.Bold, fontSize = DesignTokens.bodyText)
            Text("Detecta la confirmación.", color = ListenNavy, fontWeight = FontWeight.Bold, fontSize = DesignTokens.bodyText)
            Text("Nequi y DaviPlata mediante notificaciones PUSH.", color = ListenMuted, fontSize = DesignTokens.bodyText)
        }

        AppSegmentedSelector(
            options = listOf(
                SegmentOption(ListenMode.TIMED.name, "40 segundos"),
                SegmentOption(ListenMode.CONTINUOUS.name, "Continuo"),
            ),
            selected = modeKey,
            onSelected = { selected ->
                if (!listening) {
                    modeKey = selected
                    remaining = LISTEN_SESSION_SECONDS
                }
            },
        )

        Box(
            modifier = Modifier.fillMaxWidth().height(292.dp),
            contentAlignment = Alignment.Center,
        ) {
            repeat(3) { index ->
                val ringProgress = (pulse + index * 0.24f) % 1f
                Box(
                    Modifier
                        .size(220.dp)
                        .graphicsLayer {
                            val scale = 0.82f + ringProgress * 0.36f
                            scaleX = scale
                            scaleY = scale
                            alpha = if (listening) (1f - ringProgress) * 0.56f else 0.12f
                        }
                        .border(2.dp, Color(BLUE), CircleShape),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(174.dp)
                        .clip(CircleShape)
                        .background(if (listening) Color(0xFF102E52) else Color.White)
                        .border(7.dp, Color(BLUE), CircleShape)
                        .clickable(enabled = !isDemo) {
                            if (!allowed) {
                                settingsError = !onOpenSettings()
                                return@clickable
                            }
                            if (listening) {
                                PaymentMonitorService.stop(context)
                            } else {
                                remaining = LISTEN_SESSION_SECONDS
                                PaymentMonitorService.start(
                                    context = context,
                                    durationSeconds = if (mode == ListenMode.TIMED) LISTEN_SESSION_SECONDS else null,
                                )
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.veripago_mark),
                        contentDescription = "Escuchar notificaciones con VeriPago",
                        modifier = Modifier.size(122.dp).clip(RoundedCornerShape(26.dp)),
                    )
                }
                Text(
                    if (listening) "Pulsa para detener" else "Toca para escuchar",
                    color = ListenNavy,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = DesignTokens.bodyText,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Text(stateTitle, color = if (listening) Color(BLUE) else ListenNavy, fontWeight = FontWeight.Bold, fontSize = DesignTokens.bodyText, textAlign = TextAlign.Center)
        Text(stateDetail, color = ListenMuted, fontSize = DesignTokens.bodyText, textAlign = TextAlign.Center)
        if (!allowed && !isDemo) {
            AppButton(onClick = { settingsError = !onOpenSettings() }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.NotificationsActive, null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text("Activar permiso de escucha", fontSize = DesignTokens.bodyText)
            }
        }
        if (settingsError) {
            Text("No se pudieron abrir los ajustes de notificaciones.", color = Color(0xFFB54743), fontSize = DesignTokens.bodyText)
        }

        AppCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.NotificationsActive, null, tint = Color(BLUE), modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(
                        if (sessionCapture != null) "Última captura de esta sesión" else "Última captura registrada",
                        color = ListenNavy,
                        fontWeight = FontWeight.Bold,
                        fontSize = DesignTokens.bodyText,
                    )
                }
                HorizontalDivider(color = Color(0xFFE0E7F0))
                if (sessionCapture == null && listening) {
                    Text(
                        "Esperando una PUSH nueva de Nequi o DaviPlata…",
                        color = ListenMuted,
                        fontSize = DesignTokens.bodyText,
                    )
                }
                if (sessionCapture == null && !listening) {
                    Text(
                        "Aún no hay una captura en esta sesión.",
                        color = ListenMuted,
                        fontSize = DesignTokens.bodyText,
                    )
                }
                val displayedCapture = sessionCapture ?: latestWalletCapture
                if (displayedCapture == null) {
                    Text("No hay capturas bancarias registradas.", color = ListenMuted, fontSize = DesignTokens.bodyText)
                } else {
                    if (sessionCapture == null && listening) HorizontalDivider(color = Color(0xFFE0E7F0))
                    CaptureSummary(displayedCapture)
                }
            }
        }
    }
}

@Composable
private fun CaptureSummary(capture: CapturedNotificationEntity) {
    val wallet = when (capture.sourcePackage) {
        BankParserRuleConfig.NEQUI_PACKAGE -> "Nequi"
        BankParserRuleConfig.DAVIPLATA_PACKAGE -> "DaviPlata"
        else -> capture.sourcePackage
    }
    val status = when (capture.status) {
        "MATCHED" -> "Pago conciliado"
        "NEEDS_REVIEW" -> "Requiere revisión"
        else -> "Sin pedido conciliado"
    }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(wallet, color = ListenNavy, fontWeight = FontWeight.SemiBold, fontSize = DesignTokens.bodyText, modifier = Modifier.weight(1f))
            Text(status, color = if (capture.status == "MATCHED") Color(0xFF15966A) else Color(0xFFB77C36), fontSize = DesignTokens.bodyText)
        }
        Text(
            capture.extractedAmount?.let(::formatListenAmount) ?: "Monto no incluido en la PUSH",
            color = ListenNavy,
            fontWeight = FontWeight.Bold,
            fontSize = DesignTokens.bodyText,
        )
        Text(
            capture.extractedSender.ifBlank { "Remitente no incluido en la PUSH" },
            color = ListenMuted,
            fontSize = DesignTokens.bodyText,
        )
    }
}

private fun formatListenAmount(value: Long): String =
    "\$ ${NumberFormat.getIntegerInstance(Locale("es", "CO")).format(value)}"
