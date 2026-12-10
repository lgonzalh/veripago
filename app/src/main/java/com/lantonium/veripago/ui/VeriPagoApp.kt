package com.lantonium.veripago.ui

import android.app.Activity
import android.content.Intent
import android.graphics.ImageDecoder
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.graphics.drawable.AnimatedImageDrawable
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.provider.Settings
import android.util.Base64
import android.widget.ImageView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.lantonium.veripago.ui.components.AppButton
import com.lantonium.veripago.ui.components.AppCard
import com.lantonium.veripago.ui.components.AppOutlinedButton
import com.lantonium.veripago.ui.components.AppSegmentedSelector
import com.lantonium.veripago.ui.components.VeriFixedTextField
import com.lantonium.veripago.ui.components.VeriFixedSelector
import com.lantonium.veripago.ui.components.SegmentOption
import com.lantonium.veripago.ui.components.VeriCompactAction
import com.lantonium.veripago.ui.components.VeriSmartAccordion
import com.lantonium.veripago.ui.components.RoleAvatar
import com.lantonium.veripago.ui.components.cropToQrForDisplay
import com.lantonium.veripago.ui.theme.DesignTokens
import com.lantonium.veripago.ui.theme.VeriDimens
import com.lantonium.veripago.ui.theme.VeriType
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CustomCredential
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.work.OneTimeWorkRequestBuilder
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.request.ImageRequest
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestoreException
import com.lantonium.veripago.AppGraph
import com.lantonium.veripago.BuildConfig
import com.lantonium.veripago.R
import com.lantonium.veripago.data.FirebaseClients
import com.lantonium.veripago.data.GoogleAuthRepository
import com.lantonium.veripago.data.AdminRepository
import com.lantonium.veripago.data.AdminOverview
import com.lantonium.veripago.data.AdminOrderItem
import com.lantonium.veripago.data.AdminRule
import com.lantonium.veripago.data.PlatformRelease
import com.lantonium.veripago.data.OrderEntity
import com.lantonium.veripago.data.MerchantProduct
import com.lantonium.veripago.data.MerchantProductRepository
import com.lantonium.veripago.data.MerchantSettingsRepository
import com.lantonium.veripago.data.MerchantQrRepository
import com.lantonium.veripago.data.MerchantQrDraft
import com.lantonium.veripago.data.MerchantQrEntity
import com.lantonium.veripago.data.PendingSyncScheduler
import com.lantonium.veripago.data.UserProfile
import com.lantonium.veripago.data.BankNotificationParser
import com.lantonium.veripago.data.BankParserRuleConfig
import com.lantonium.veripago.data.BankRuleEntity
import com.lantonium.veripago.util.VersionHelper
import com.lantonium.veripago.util.buildPaymentWhatsAppMessage
import com.lantonium.veripago.service.PaymentMonitorService
import com.lantonium.veripago.service.VoiceConfirmationEngine
import com.lantonium.veripago.service.VoiceTestState
import com.lantonium.veripago.service.voiceTestStatusMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale
import java.text.NumberFormat
import kotlin.math.roundToLong

private val Navy = Color(0xFF0C2442)
private val Muted = Color(0xFF758398)
private val Green = Color(0xFF15966A)

@Composable
private fun rememberKeyboardVisible(): Boolean {
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    val view = LocalView.current
    var windowShowsKeyboard by remember(view) { mutableStateOf(false) }
    DisposableEffect(view) {
        val root = view.rootView
        val visibleFrame = Rect()
        val listener = android.view.ViewTreeObserver.OnGlobalLayoutListener {
            root.getWindowVisibleDisplayFrame(visibleFrame)
            val displayHeight = root.resources.displayMetrics.heightPixels
            val obscuredHeight = maxOf(displayHeight - visibleFrame.bottom, displayHeight - root.height)
            windowShowsKeyboard = obscuredHeight > displayHeight * 0.18f
        }
        root.viewTreeObserver.addOnGlobalLayoutListener(listener)
        onDispose { root.viewTreeObserver.removeOnGlobalLayoutListener(listener) }
    }
    return imeBottom > 0 || windowShowsKeyboard
}

private data class AndroidPaymentMethod(
    val provider: String,
    val qrImageUrl: String,
    val paymentKeyLabel: String,
    val beneficiaryName: String,
)

internal data class ChargeDraftLine(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String = "",
    val unitPriceText: String = "",
    val quantityText: String = "1",
    val catalogProductId: String? = null,
)

private val chargeDraftLinesSaver = listSaver<List<ChargeDraftLine>, String>(
    save = { lines -> lines.flatMap { line ->
        listOf(line.id, line.name, line.unitPriceText, line.quantityText, line.catalogProductId.orEmpty())
    } },
    restore = { values ->
        if (values.size % 5 != 0) emptyList() else values.chunked(5).map { fields ->
            ChargeDraftLine(
                id = fields[0],
                name = fields[1],
                unitPriceText = fields[2],
                quantityText = fields[3],
                catalogProductId = fields[4].takeIf(String::isNotEmpty),
            )
        }
    },
)

internal data class ProductPriceBreakdown(val beforeVat: Long, val vatAmount: Long, val withVat: Long)

internal data class MerchantAdjustment(val enabled: Boolean = false, val mode: String = "FIXED", val value: Double = 0.0)

internal fun adjustmentAmount(base: Long, adjustment: MerchantAdjustment): Long {
    if (!adjustment.enabled || base <= 0L) return 0L
    return if (adjustment.mode == "PERCENT") (base * adjustment.value / 100.0).roundToLong() else adjustment.value.roundToLong()
}

internal fun adjustedUnitPrice(base: Long, adjustment: MerchantAdjustment): Long = base + adjustmentAmount(base, adjustment)

internal fun calculateChargeTotal(lines: List<ChargeDraftLine>, perProduct: MerchantAdjustment, perOrder: MerchantAdjustment): Long {
    val subtotal = lines.sumOf { line ->
        adjustedUnitPrice(line.unitPriceText.toLongOrNull() ?: 0L, perProduct) * (line.quantityText.toIntOrNull()?.coerceIn(1, 100) ?: 1)
    }
    return subtotal + adjustmentAmount(subtotal, perOrder)
}

private fun adjustmentFromMap(value: Any?): MerchantAdjustment {
    val data = value as? Map<*, *> ?: return MerchantAdjustment()
    val mode = (data["mode"] as? String)?.takeIf { it == "FIXED" || it == "PERCENT" } ?: "FIXED"
    val amount = (data["value"] as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0
    return MerchantAdjustment(data["enabled"] as? Boolean ?: false, mode, amount)
}

internal fun parseAdjustmentDraft(enabled: Boolean, mode: String, raw: String): MerchantAdjustment {
    if (mode != "FIXED" && mode != "PERCENT") error("Elige valor fijo o porcentaje.")
    val value = raw.trim().replace(',', '.').toDoubleOrNull() ?: if (raw.isBlank()) 0.0 else error("Escribe un valor válido.")
    if (enabled && value <= 0.0) error("Escribe un valor mayor que cero o desactiva este ajuste.")
    if (mode == "PERCENT" && value > 100.0) error("El porcentaje no puede superar 100%.")
    if (mode == "FIXED" && (value % 1.0 != 0.0 || value > 1_000_000_000.0)) error("El valor fijo debe ser un monto entero, hasta \$ 1.000.000.000.")
    return MerchantAdjustment(enabled, mode, value)
}

internal fun parseVatRate(raw: String): Double? {
    if (raw.isBlank()) return 0.0
    return raw.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..100.0 }
}

internal fun calculateProductPricing(enteredPrice: Long, vatRate: Double, includesVat: Boolean): ProductPriceBreakdown {
    if (enteredPrice <= 0 || vatRate <= 0.0) return ProductPriceBreakdown(enteredPrice, 0, enteredPrice)
    return if (includesVat) {
        val beforeVat = (enteredPrice / (1.0 + vatRate / 100.0)).roundToLong()
        ProductPriceBreakdown(beforeVat, enteredPrice - beforeVat, enteredPrice)
    } else {
        val vat = (enteredPrice * vatRate / 100.0).roundToLong()
        ProductPriceBreakdown(enteredPrice, vat, enteredPrice + vat)
    }
}

private fun demoMerchantProduct() = MerchantProduct(
    id = "demo-product-1",
    name = "Producto de prueba",
    enteredPrice = 11900,
    vatRate = 19.0,
    priceIncludesVat = true,
    priceWithoutVat = 10000,
    vatAmount = 1900,
    priceWithVat = 11900,
)

private const val DEMO_MERCHANT_UID = "demo-paula-local"

private fun isDemoMerchant(profile: UserProfile): Boolean =
    BuildConfig.DEBUG && profile.uid == DEMO_MERCHANT_UID

private fun demoMerchantProfile() = UserProfile(
    uid = DEMO_MERCHANT_UID,
    email = "correapaula882@gmail.com",
    displayName = "Paula Correa",
    photoUrl = "",
    role = "COMERCIANTE",
    isActive = true,
    loyaltyPoints = 0,
)

private fun demoMerchantOrders() = listOf(
    OrderEntity(
        orderId = "demo-order-verified",
        orderCode = "VP-DEMO-101",
        merchantId = DEMO_MERCHANT_UID,
        customerUid = null,
        customerName = "Cliente de prueba",
        customerPhone = "",
        itemsJson = "[]",
        totalAmount = 48500,
        checkoutChannel = "DEMO",
        paymentStatus = "VERIFIED",
        deliveryStatus = "PENDING",
        matchedNotificationId = null,
        createdAt = System.currentTimeMillis() - 60_000,
        updatedAt = System.currentTimeMillis() - 60_000,
    ),
    OrderEntity(
        orderId = "demo-order-pending",
        orderCode = "VP-DEMO-102",
        merchantId = DEMO_MERCHANT_UID,
        customerUid = null,
        customerName = "Pedido pendiente",
        customerPhone = "",
        itemsJson = "[]",
        totalAmount = 25000,
        checkoutChannel = "DEMO",
        paymentStatus = "PENDING",
        deliveryStatus = "PENDING",
        matchedNotificationId = null,
        createdAt = System.currentTimeMillis() - 30_000,
        updatedAt = System.currentTimeMillis() - 30_000,
    ),
)

private val paymentProviderNames = mapOf("NEQUI" to "Nequi", "DAVIPLATA" to "DaviPlata", "BRE_B" to "Bre-B", "OTHER" to "Otro QR")
private fun paymentProviderLogo(provider: String): Int? = when (provider) {
    "NEQUI" -> R.drawable.logo_nequi
    "DAVIPLATA" -> R.drawable.logo_daviplata
    "BRE_B" -> R.drawable.logo_breb
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VeriPagoApp(activity: Activity) {
    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var demoOrders by remember { mutableStateOf(demoMerchantOrders()) }
    var catalogProducts by remember { mutableStateOf(emptyList<MerchantProduct>()) }
    var catalogLoadError by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var listenerAccessGranted by remember { mutableStateOf(isPaymentListenerAccessGranted(context)) }

    DisposableEffect(activity, profile?.uid, profile?.role) {
        val role = profile?.role
        val lifecycleOwner = activity as? LifecycleOwner
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = isPaymentListenerAccessGranted(context)
                listenerAccessGranted = granted
                if (role == "COMERCIANTE" && granted) startPaymentListener(context)
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose { lifecycleOwner?.lifecycle?.removeObserver(observer) }
    }

    DisposableEffect(profile?.uid, profile?.role) {
        val merchantId = profile?.takeIf { it.role == "COMERCIANTE" && !isDemoMerchant(it) }?.uid
        val syncManager = merchantId?.let { id -> AppGraph.syncManager().also { it.start(id) } }
        onDispose { syncManager?.stop() }
    }

    LaunchedEffect(Unit) {
        val splashStartedAt = System.currentTimeMillis()
        val cached = runCatching { AppGraph.profileCache.read() }.getOrNull()
        profile = cached?.takeIf { it.role == "COMERCIANTE" || it.role == "ADMINISTRADOR" }
        if (cached != null && profile == null) AppGraph.profileCache.clear()
        val currentUser = FirebaseClients.auth?.currentUser
        val splashTimeRemaining = 3_000L - (System.currentTimeMillis() - splashStartedAt)
        if (splashTimeRemaining > 0) delay(splashTimeRemaining)
        // Show the locally restored session without waiting for a network round trip.
        loading = false
        if (currentUser != null && FirebaseClients.firestore != null) {
            runCatching {
                val userDoc = FirebaseClients.getUserProfile(currentUser.uid)
                val role = userDoc.getString("role").orEmpty()
                if (userDoc.exists() && (role == "COMERCIANTE" || role == "ADMINISTRADOR") && userDoc.getBoolean("isActive") == true) {
                    val saved = UserProfile(currentUser.uid, userDoc.getString("email").orEmpty(), userDoc.getString("displayName").orEmpty(),
                        userDoc.getString("photoUrl").orEmpty(), role, true, userDoc.getLong("loyaltyPoints") ?: 0L)
                    profile = saved
                    AppGraph.profileCache.save(saved)
                } else {
                    FirebaseClients.auth?.signOut()
                    AppGraph.profileCache.clear()
                    profile = null
                    error = "Inicia sesión en la app web para registrar tu perfil de comerciante."
                }
            }.onFailure { error = signInErrorMessage(it) }
        }
    }

    LaunchedEffect(profile?.uid, profile?.role) {
        val merchant = profile?.takeIf { it.role == "COMERCIANTE" }
        catalogProducts = emptyList()
        catalogLoadError = ""
        if (merchant == null) return@LaunchedEffect
        if (isDemoMerchant(merchant)) {
            catalogProducts = listOf(demoMerchantProduct())
            return@LaunchedEffect
        }
        val repository = MerchantProductRepository()
        runCatching { repository.load(merchant.uid) }
            .onSuccess { catalogProducts = it }
            .onFailure { catalogLoadError = "No se pudo cargar tu catálogo. Inténtalo de nuevo más tarde." }
        repository.observe(merchant.uid).collect { catalogProducts = it }
    }

    val credentialManager = remember { CredentialManager.create(context) }
    val signInWithGoogle: () -> Unit = {
        error = ""
        scope.launch {
            try {
                if (!FirebaseClients.isConfigured) error("Firebase aún no está configurado en este build.")
                if (BuildConfig.WEB_CLIENT_ID.isBlank()) error("Falta webClientId para Google Credential Manager en local.properties.")
                val signInOption = GetSignInWithGoogleOption.Builder(BuildConfig.WEB_CLIENT_ID).build()
                val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
                val credential = credentialManager.getCredential(activity, request).credential
                if (credential !is CustomCredential || credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    error("Google no devolvió una credencial compatible.")
                }
                val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authRepo = GoogleAuthRepository(context, AppGraph.profileCache)
                profile = authRepo.signIn(token)
                error = ""
                if (profile?.role == "COMERCIANTE") requestPaymentListenerAccess(context)
                snackbar.showSnackbar("Hola, ${profile?.displayName?.substringBefore(' ')}. Tu espacio está listo.")
            } catch (exception: GetCredentialCancellationException) {
                error = "Se canceló el inicio de sesión con Google."
            } catch (exception: NoCredentialException) {
                error = "No se encontró una cuenta de Google disponible en este dispositivo."
            } catch (exception: GetCredentialException) {
                error = "Google no pudo ofrecer una cuenta. Revisa la conexión e inténtalo de nuevo."
            } catch (exception: Exception) {
                error = signInErrorMessage(exception)
            }
        }
    }

    val nav = rememberNavController()
    val navEntry by nav.currentBackStackEntryAsState()
    val currentRoute = navEntry?.destination?.route ?: "inicio"
    val keyboardVisible = rememberKeyboardVisible()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (!loading && !(keyboardVisible && currentRoute in setOf("inicio", "catalogo", "perfil"))) TopAppBar(
                navigationIcon = {
                    if (!loading && currentRoute == "acerca") IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                title = { Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.veripago_mark),
                        contentDescription = "Logo VeriPago",
                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(11.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(Modifier.width(9.dp))
                    Column {
                        Text("VeriPago", color = Navy, fontWeight = FontWeight.Bold, fontSize = DesignTokens.bodyText)
                        Text(VersionHelper.getGreekVersionString(), color = Muted, fontSize = DesignTokens.bodyText, maxLines = 1)
                        Text("ECOSISTEMA DE VERIFICACIÓN DE PAGOS", color = Muted, fontSize = DesignTokens.bodyText, letterSpacing = 0.35.sp, maxLines = 1)
                    }
                } },
                actions = {
                    if (!loading && currentRoute !in setOf("acerca", "perfil")) IconButton(
                        onClick = { nav.navigate("acerca") },
                        modifier = Modifier.clip(CircleShape).background(Color(0xFF2168D4)).size(40.dp),
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Acerca de VeriPago", tint = Color.White)
                    }
                    if (profile != null) {
                        val signedInProfile = profile!!
                        RoleAvatar(
                            photoUrl = signedInProfile.photoUrl,
                            displayName = signedInProfile.displayName,
                            role = signedInProfile.role,
                            size = 36.dp,
                            onClick = { nav.navigate("perfil") },
                        )
                        IconButton(onClick = {
                            scope.launch {
                                if (!isDemoMerchant(signedInProfile)) {
                                    FirebaseClients.auth?.signOut()
                                    AppGraph.profileCache.clear()
                                }
                                profile = null
                                nav.navigate("inicio") {
                                    popUpTo(nav.graph.findStartDestination().id) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }) {
                            Image(
                                painter = painterResource(R.drawable.logout),
                                contentDescription = "Cerrar sesión",
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (!loading && profile != null && currentRoute != "acerca" && !keyboardVisible) {
                NavigationBar(containerColor = Color.White) {
                    val entries = when (profile?.role) {
                        "COMERCIANTE" -> listOf(
                            "inicio" to "Cobrar",
                            "estado" to "Escuchar",
                            "pedidos" to "Pedidos",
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
                    entries.forEach { (route, label) ->
                        val selected = currentRoute == route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                nav.navigate(route) {
                                    val isStartDestination = route == nav.graph.findStartDestination().route
                                    popUpTo(nav.graph.findStartDestination().id) {
                                        inclusive = isStartDestination
                                        saveState = !isStartDestination
                                    }
                                    launchSingleTop = true
                                    restoreState = !isStartDestination
                                }
                            },
                            icon = {
                                val icon = when (route) {
                                    "pedidos" -> Icons.Default.CheckCircle
                                    "catalogo" -> Icons.Default.Storefront
                                    "perfil" -> Icons.Default.AccountCircle
                                    "estado" -> Icons.Default.NotificationsActive
                                    "reglas" -> Icons.Default.NotificationsActive
                                    "usuarios" -> Icons.Default.AccountCircle
                                    "plataforma" -> Icons.Default.Storefront
                                    else -> Icons.Default.QrCode2
                                }
                                Icon(icon, contentDescription = null)
                            },
                            label = {
                                Text(
                                    label,
                                    modifier = Modifier.fillMaxWidth(),
                                    fontSize = DesignTokens.bodyText,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                        )
                    }
                }
            }
        },
    ) { padding ->
        if (loading) {
            Box(
                Modifier.fillMaxSize().padding(padding).background(Color(0xFF071A32)),
                contentAlignment = Alignment.Center,
            ) {
                VeriPagoAnimatedSplash(Modifier.fillMaxWidth().height(500.dp).padding(horizontal = 36.dp))
                Text(
                    "Ecosistema de verificación de pagos",
                    modifier = Modifier.align(Alignment.Center).offset(y = 98.dp)
                        .background(Color(0xFF071A32)).padding(horizontal = 6.dp, vertical = 1.dp),
                    color = Color.White,
                    fontSize = DesignTokens.bodyText,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        } else {
            NavHost(navController = nav, startDestination = "inicio", modifier = Modifier.padding(padding)) {
                composable("inicio") {
                    val signedInProfile = profile
                    if (signedInProfile == null) {
                        LandingScreen(
                            modifier = Modifier,
                            configured = FirebaseClients.isConfigured,
                            error = error,
                            onLogin = signInWithGoogle,
                            onRegister = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://veripago-9cda6.web.app/VeriPago/"))) },
                        )
                    } else when (signedInProfile.role) {
                        "COMERCIANTE" -> MerchantScreen(signedInProfile, demoOrders, { demoOrders = it }, catalogProducts, catalogLoadError, { nav.navigate("catalogo") }, onError = { error = it; scope.launch { snackbar.showSnackbar(it) } })
                        "ADMINISTRADOR" -> AdminScreen()
                        else -> MerchantScreen(signedInProfile, demoOrders, { demoOrders = it }, catalogProducts, catalogLoadError, { nav.navigate("catalogo") }, onError = { error = it; scope.launch { snackbar.showSnackbar(it) } })
                    }
                }
                composable("acerca") { AboutScreen() }
                composable("perfil") { profile?.let {
                    ProfileScreen(
                        it,
                        paymentListenerAccessGranted = listenerAccessGranted,
                        onOpenNotificationSettings = { openPaymentListenerSettings(context) },
                        onProfileUpdated = { updated -> profile = updated },
                    )
                } }
                composable("pedidos") { profile?.let { OrdersScreen(it, demoOrders, { demoOrders = it }) } }
                composable("catalogo") {
                    profile?.takeIf { it.role == "COMERCIANTE" }?.let { merchant ->
                        MerchantCatalogScreen(merchant, catalogProducts, catalogLoadError, compact = keyboardVisible) { catalogProducts = it }
                    }
                }
                composable("estado") {
                    ListenScreen(
                        isDemo = profile?.let(::isDemoMerchant) == true,
                        allowed = listenerAccessGranted,
                        onOpenSettings = { openPaymentListenerSettings(context) },
                    )
                }
                composable("reglas") { if (profile?.role == "ADMINISTRADOR") AdminRulesScreen() else profile?.let { MerchantScreen(it, demoOrders, { demoOrders = it }, catalogProducts, catalogLoadError, { nav.navigate("catalogo") }, onError = { error = it }) } }
                composable("usuarios") { if (profile?.role == "ADMINISTRADOR") AdminUsersScreen(profile!!) else profile?.let { MerchantScreen(it, demoOrders, { demoOrders = it }, catalogProducts, catalogLoadError, { nav.navigate("catalogo") }, onError = { error = it }) } }
                composable("plataforma") { if (profile?.role == "ADMINISTRADOR") AdminPlatformScreen() else profile?.let { MerchantScreen(it, demoOrders, { demoOrders = it }, catalogProducts, catalogLoadError, { nav.navigate("catalogo") }, onError = { error = it }) } }
            }
        }
    }

}

private fun signInErrorMessage(exception: Throwable): String {
    val message = exception.localizedMessage.orEmpty()
    val firestoreException = exception as? FirebaseFirestoreException
    return when {
        firestoreException?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "No se pudo validar tu perfil de acceso. Inténtalo más tarde o contacta con soporte."
        firestoreException?.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
        firestoreException?.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ||
        message.contains("client is offline", ignoreCase = true)
            -> "No se pudo conectar con VeriPago. Revisa la conexión e inténtalo de nuevo."
        else -> message.ifBlank { "No se pudo iniciar sesión." }
    }
}

private fun firestoreWriteErrorMessage(exception: Throwable, action: String, fallback: String): String {
    val firestoreException = generateSequence(exception) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    return if (firestoreException?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
        "No se pudo $action. Tu cuenta no tiene autorización para realizar este cambio."
    } else {
        exception.localizedMessage?.takeIf(String::isNotBlank) ?: fallback
    }
}

private fun merchantAdjustmentErrorMessage(exception: Throwable): String {
    val firestoreException = generateSequence(exception) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    return when (firestoreException?.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> "No se guardaron los ajustes. La configuración del servicio requiere una actualización."
        FirebaseFirestoreException.Code.NOT_FOUND -> "No se pudo actualizar un enlace de cobro del negocio. Recarga e inténtalo de nuevo."
        FirebaseFirestoreException.Code.UNAVAILABLE -> "No se guardaron los ajustes. Revisa tu conexión e inténtalo de nuevo."
        else -> "No se guardaron los ajustes. Inténtalo de nuevo."
    }
}

@Composable
private fun VeriPagoAnimatedSplash(modifier: Modifier) {
    val context = LocalContext.current
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val drawable = remember(context) {
            runCatching {
                ImageDecoder.decodeDrawable(ImageDecoder.createSource(context.resources, R.drawable.veripago_splash))
                    as? AnimatedImageDrawable
            }.getOrNull()
        }
        DisposableEffect(drawable) {
            drawable?.start()
            onDispose { drawable?.stop() }
        }
        AndroidView(
            modifier = modifier,
            factory = { viewContext ->
                ImageView(viewContext).apply {
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setImageDrawable(drawable)
                }
            },
            update = { it.setImageDrawable(drawable) },
        )
    } else {
        AsyncImage(
            model = remember {
                ImageRequest.Builder(context)
                    .data(R.drawable.veripago_splash)
                    .decoderFactory(GifDecoder.Factory())
                    .build()
            },
            contentDescription = "Animación de inicio de VeriPago",
            modifier = modifier,
        )
    }
}

@Composable
private fun LandingScreen(modifier: Modifier, configured: Boolean, error: String, onLogin: () -> Unit, onRegister: () -> Unit) {
    Column(modifier.fillMaxSize().background(Color(0xFFF5F7FA))) {
        Column(Modifier.weight(1f).padding(horizontal = 24.dp).padding(top = 34.dp), verticalArrangement = Arrangement.Center) {
            Text("COBRA DIRECTO. CONFIRMA AL INSTANTE.", color = Green, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
            Spacer(Modifier.height(16.dp))
            Text("El pago llega.\nVeriPago lo confirma en voz alta.", color = Navy, fontSize = VeriType.ScreenTitle, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(13.dp))
            Text("Muestra tu QR, o envía un link por Whatsapp y recibe en Nequi, Daviplata o Bre-B para verificar el pago de cada pedido desde un solo lugar.", color = Muted, fontSize = DesignTokens.bodyText, lineHeight = 20.sp)
            Spacer(Modifier.height(24.dp))
            FeatureLine(Icons.Default.QrCode2, "Cobra con QR o comparte por WhatsApp")
            FeatureLine(Icons.Default.VolumeUp, "Escucha la confirmación del pago")
            FeatureLine(Icons.Default.CheckCircle, "Entrega con el pago verificado")
        }
        Column(Modifier.fillMaxWidth().background(Color.White).padding(22.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Button(onClick = onLogin, modifier = Modifier.fillMaxWidth().height(51.dp), shape = RoundedCornerShape(12.dp)) {
                Image(painterResource(R.drawable.google_logo), contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(9.dp))
                Text("Continuar con Google", fontWeight = FontWeight.SemiBold)
            }
            if (error.isNotBlank()) Text(error, color = Color(0xFFB44743), fontSize = DesignTokens.bodyText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            if (!configured) Text("Configura Google Sign-In en Firebase para habilitar el acceso.", color = Muted, fontSize = DesignTokens.bodyText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = onRegister, modifier = Modifier.fillMaxWidth()) { Text("Registrar perfil de comerciante en la web") }
        }
    }
}

@Composable
private fun FeatureLine(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 7.dp)) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFEAF4FF)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color(0xFF3578D8), modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp)); Text(label, color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ProfileScreen(
    profile: UserProfile,
    paymentListenerAccessGranted: Boolean,
    onOpenNotificationSettings: () -> Boolean,
    onProfileUpdated: (UserProfile) -> Unit,
) {
    val isDemo = isDemoMerchant(profile)
    val keyboardVisible = rememberKeyboardVisible()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var voiceTestState by remember(profile.uid) { mutableStateOf(VoiceTestState.INITIALIZING) }
    val adminVoiceConfirmation = remember(context, profile.uid, profile.role) {
        if (profile.role == "ADMINISTRADOR") VoiceConfirmationEngine(context) { voiceTestState = it } else null
    }
    DisposableEffect(adminVoiceConfirmation) {
        onDispose { adminVoiceConfirmation?.release() }
    }
    var whatsappNumber by rememberSaveable(profile.uid) { mutableStateOf("") }
    var whatsappDraft by rememberSaveable(profile.uid) { mutableStateOf("") }
    var paymentMethods by remember(profile.uid) { mutableStateOf(emptyList<AndroidPaymentMethod>()) }
    var defaultQrProvider by rememberSaveable(profile.uid) { mutableStateOf("") }
    var loadingContact by remember(profile.uid) { mutableStateOf(!isDemo && profile.role == "COMERCIANTE") }
    var savingContact by remember { mutableStateOf(false) }
    var savingDefaultQr by remember { mutableStateOf(false) }
    var contactMessage by remember { mutableStateOf("") }
    var pendingQrProvider by remember { mutableStateOf("") }
    var uploadingQrProvider by remember { mutableStateOf("") }
    var qrMessage by remember { mutableStateOf("") }
    var qrMessageIsError by remember { mutableStateOf(false) }
    var notificationSettingsMessage by remember { mutableStateOf("") }
    LaunchedEffect(profile.uid, isDemo) {
        if (!isDemo && profile.role == "COMERCIANTE") {
            runCatching {
                MerchantSettingsRepository().load(profile.uid, "contact")["whatsappNumber"] as? String ?: ""
            }.onSuccess { number ->
                val displayNumber = formatColombianWhatsappNumber(number)
                whatsappNumber = displayNumber
                whatsappDraft = displayNumber
            }
                .onFailure { contactMessage = "No se pudo cargar el contacto de WhatsApp." }
            defaultQrProvider = runCatching {
                MerchantSettingsRepository().load(profile.uid, "payment")["defaultQrProvider"] as? String ?: ""
            }.getOrDefault("")
            val linkMethods = runCatching {
                FirebaseClients.firestore?.collection("payment_links")
                    ?.whereEqualTo("merchantId", profile.uid)
                    ?.whereEqualTo("defaultMode", "IN_SITU_QR")
                    ?.whereEqualTo("isActive", true)?.limit(1)?.get()?.await()?.documents?.firstOrNull()
            }.getOrNull()?.let(::parsePaymentMethods).orEmpty()
            val savedQrs = runCatching { MerchantQrRepository().loadAll(profile.uid) }.getOrDefault(emptyList())
            paymentMethods = mergePaymentMethods(linkMethods, savedQrs, profile.uid)
            loadingContact = false
        }
    }
    val qrPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val provider = pendingQrProvider
        if (uri != null && provider.isNotBlank()) scope.launch {
            uploadingQrProvider = provider
            qrMessage = ""
            qrMessageIsError = false
            runCatching { uploadAndSaveWalletQr(context, profile, provider, uri) }
                .onSuccess { (methods, synced) ->
                    paymentMethods = methods
                    qrMessage = if (synced) "QR guardado y sincronizado." else "QR guardado aquí; se sincronizará al recuperar la conexión."
                    qrMessageIsError = false
                }
                .onFailure { qrMessage = qrUploadErrorMessage(it); qrMessageIsError = true }
            uploadingQrProvider = ""
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA)).imePadding()
            .padding(horizontal = 10.dp, vertical = if (keyboardVisible) 2.dp else 6.dp),
        verticalArrangement = Arrangement.spacedBy(if (keyboardVisible) 4.dp else 7.dp),
    ) {
        if (!keyboardVisible) {
            if (isDemo) DemoNotice()
            AppCard {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    RoleAvatar(
                        photoUrl = profile.photoUrl,
                        displayName = profile.displayName,
                        role = profile.role,
                        size = 46.dp,
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(profile.displayName.ifBlank { "Usuario de Google" }, color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(profile.email, color = Muted, fontSize = DesignTokens.bodyText, maxLines = 1)
                        Text(if (profile.role == "ADMINISTRADOR") "Administrador" else "Comerciante", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Medium)
                    }
                }
            }
            if (profile.role == "ADMINISTRADOR" && adminVoiceConfirmation != null) {
                AdminVoiceTestCard(voiceTestState, adminVoiceConfirmation::announceTest)
            }
        }
        if (profile.role == "ADMINISTRADOR") {
            EditableProfileCard(
                profile = profile,
                compact = keyboardVisible,
                onProfileUpdated = onProfileUpdated,
            )
        }
        if (profile.role == "COMERCIANTE") {
            AppCard {
                Column(Modifier.fillMaxWidth().padding(if (keyboardVisible) 8.dp else 10.dp), verticalArrangement = Arrangement.spacedBy(if (keyboardVisible) 4.dp else 6.dp)) {
                    Text("WhatsApp del comercio", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold, maxLines = 1)
                    if (isDemo) {
                        Text("En la prueba no se guarda ni se publica ningún número.", color = Color(0xFFB54743), fontSize = DesignTokens.bodyText)
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            VeriFixedTextField(
                                value = whatsappDraft,
                                onValueChange = { whatsappDraft = sanitizeColombianWhatsappInput(it); contactMessage = "" },
                                label = "Número del comerciante",
                                placeholder = "3000000000",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                enabled = !loadingContact && !savingContact,
                                modifier = Modifier.weight(1f),
                            )
                            AppButton(
                                enabled = !loadingContact && !savingContact && whatsappDraft != whatsappNumber,
                                onClick = {
                                    val normalized = normalizeWhatsappNumber(whatsappDraft)
                                    if (normalized == null) contactMessage = "Ingresa un número válido, por ejemplo 3000000000."
                                    else scope.launch {
                                        savingContact = true
                                        contactMessage = ""
                                        runCatching {
                                            MerchantSettingsRepository().saveContact(profile.uid, normalized)
                                        }.onSuccess { synced ->
                                            val displayNumber = formatColombianWhatsappNumber(normalized)
                                            whatsappNumber = displayNumber
                                            whatsappDraft = displayNumber
                                            contactMessage = if (synced) "Número guardado y sincronizado." else "Guardado aquí; se sincronizará al recuperar la conexión."
                                            if (!synced) PendingSyncScheduler.request(context)
                                        }.onFailure { contactMessage = firestoreWriteErrorMessage(it, "guardar el número", "No se pudo guardar el número.") }
                                        savingContact = false
                                    }
                                },
                                modifier = Modifier,
                            ) { Text(if (loadingContact) "…" else if (savingContact) "…" else "Guardar", fontSize = DesignTokens.bodyText) }
                        }
                        if (contactMessage.isNotBlank()) Text(contactMessage, color = if (contactMessage.startsWith("No se pudo") || contactMessage.startsWith("Ingresa")) Color(0xFFB54743) else Green, fontSize = DesignTokens.bodyText, maxLines = 1)
                    }
                }
            }
            if (!keyboardVisible) AppCard {
                Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Códigos QR", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        if (loadingContact) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    }
                    Text("Elige el QR principal para tus recaudos.", color = Muted, fontSize = DesignTokens.fieldLabel, maxLines = 1)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("NEQUI", "DAVIPLATA", "BRE_B").forEach { provider ->
                            val method = paymentMethods.find { it.provider == provider }
                            val logo = paymentProviderLogo(provider)
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (logo != null) Image(painterResource(logo), contentDescription = paymentProviderNames[provider], modifier = Modifier.size(22.dp))
                                Box(
                                    Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF5F7FA)).border(1.dp, Color(0xFFE0E7F0), RoundedCornerShape(10.dp))
                                        .clickable(enabled = !isDemo && uploadingQrProvider.isBlank()) { pendingQrProvider = provider; qrPicker.launch(arrayOf("image/png", "image/jpeg", "image/webp")) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (method?.qrImageUrl?.isNotBlank() == true) {
                                        MerchantQrImage(profile.uid, provider, Modifier.fillMaxSize().padding(4.dp), "Vista previa del QR")
                                    } else Icon(Icons.Default.QrCode2, contentDescription = null, tint = Color(0xFF9AAAC0), modifier = Modifier.size(36.dp))
                                    if (uploadingQrProvider == provider) CircularProgressIndicator(Modifier.align(Alignment.Center).size(24.dp), strokeWidth = 2.dp)
                                }
                                AppOutlinedButton(
                                    enabled = !isDemo && uploadingQrProvider.isBlank(),
                                    onClick = { pendingQrProvider = provider; qrPicker.launch(arrayOf("image/png", "image/jpeg", "image/webp")) },
                                    modifier = Modifier.fillMaxWidth(),
                                ) { Text(if (method == null) "Cargar" else "Cambiar", fontSize = DesignTokens.bodyText, maxLines = 1) }
                                Row(Modifier.fillMaxWidth().heightIn(min = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = method != null && defaultQrProvider == provider,
                                        onCheckedChange = { checked ->
                                            if (method != null && !savingDefaultQr) {
                                                val nextProvider = if (checked) provider else ""
                                                defaultQrProvider = nextProvider
                                                savingDefaultQr = true
                                                scope.launch {
                                                    qrMessage = ""
                                                    runCatching { MerchantSettingsRepository().saveDefaultQrProvider(profile.uid, nextProvider) }
                                                        .onSuccess { synced ->
                                                            qrMessage = if (synced) "QR predeterminado actualizado." else "Selección guardada; se sincronizará al recuperar la conexión."
                                                            qrMessageIsError = false
                                                            if (!synced) PendingSyncScheduler.request(context)
                                                        }
                                                        .onFailure {
                                                            qrMessage = "Selección guardada en este dispositivo; se reintentará la sincronización."
                                                            qrMessageIsError = false
                                                            PendingSyncScheduler.request(context)
                                                        }
                                                    savingDefaultQr = false
                                                }
                                            }
                                        },
                                        enabled = method != null && !isDemo && !savingDefaultQr,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Text("Principal", color = if (method != null) Navy else Muted, fontSize = VeriType.Label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    if (!isDemo) {
                        HorizontalDivider(color = Color(0xFFE0E7F0))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = if (paymentListenerAccessGranted) Green else Color(0xFFB77C36),
                                modifier = Modifier.size(19.dp),
                            )
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    if (paymentListenerAccessGranted) "Lectura de pagos activada" else "Activa la lectura de pagos",
                                    color = Navy,
                                    fontSize = DesignTokens.bodyText,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "VeriPago lee avisos de abonos de tus billeteras.",
                                    color = Muted,
                                    fontSize = DesignTokens.fieldLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            TextButton(onClick = {
                                notificationSettingsMessage = if (onOpenNotificationSettings()) "" else "No se pudieron abrir los ajustes del teléfono."
                            }) {
                                Text(if (paymentListenerAccessGranted) "Administrar" else "Activar", fontSize = DesignTokens.fieldLabel, maxLines = 1)
                            }
                        }
                        if (notificationSettingsMessage.isNotBlank()) {
                            Text(notificationSettingsMessage, color = Color(0xFFB54743), fontSize = DesignTokens.fieldLabel, maxLines = 1)
                        }
                    }
                    if (qrMessage.isNotBlank()) Text(qrMessage, color = if (qrMessageIsError) Color(0xFFB54743) else Green, fontSize = DesignTokens.bodyText, maxLines = 2)
                    if (isDemo) Text("La carga está disponible en tu cuenta de comerciante.", color = Muted, fontSize = DesignTokens.bodyText, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun EditableProfileCard(
    profile: UserProfile,
    compact: Boolean,
    onProfileUpdated: (UserProfile) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var displayName by rememberSaveable(profile.uid, profile.displayName) {
        mutableStateOf(profile.displayName)
    }
    var photoUrl by rememberSaveable(profile.uid, profile.photoUrl) {
        mutableStateOf(profile.photoUrl)
    }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    val draft = ProfileEditDraft(displayName, photoUrl)
    val changed = draft.normalized() != ProfileEditDraft(profile.displayName, profile.photoUrl)

    AppCard {
        Column(
            Modifier.fillMaxWidth().padding(if (compact) 8.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 7.dp),
        ) {
            Text("Editar perfil", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
            Text(
                "Puedes cambiar cómo aparece tu cuenta. El correo y el rol se administran por separado.",
                color = Muted,
                fontSize = DesignTokens.bodyText,
                maxLines = 2,
            )
            VeriFixedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(80); message = "" },
                label = "Nombre visible",
                enabled = !saving,
                modifier = Modifier.fillMaxWidth(),
            )
            VeriFixedTextField(
                value = photoUrl,
                onValueChange = { photoUrl = it.take(500); message = "" },
                label = "Foto de perfil (URL HTTPS)",
                placeholder = "Déjalo vacío para usar tus iniciales",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                enabled = !saving,
                modifier = Modifier.fillMaxWidth(),
            )
            AppButton(
                enabled = changed && !saving,
                onClick = {
                    val validationError = validateProfileEdit(draft)
                    if (validationError != null) {
                        message = validationError
                        isError = true
                    } else {
                        scope.launch {
                            saving = true
                            message = ""
                            isError = false
                            val normalized = draft.normalized()
                            val updated = profile.copy(
                                displayName = normalized.displayName,
                                photoUrl = normalized.photoUrl,
                            )
                            runCatching {
                                FirebaseClients.updateOwnProfile(updated)
                                AppGraph.profileCache.save(updated)
                            }.onSuccess {
                                displayName = updated.displayName
                                photoUrl = updated.photoUrl
                                onProfileUpdated(updated)
                                message = "Perfil actualizado."
                            }.onFailure {
                                message = firestoreWriteErrorMessage(it, "guardar el perfil", "No se pudo guardar tu perfil.")
                                isError = true
                            }
                            saving = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                compact = compact,
            ) {
                Text(if (saving) "Guardando…" else "Guardar perfil", fontSize = DesignTokens.bodyText)
            }
            if (message.isNotBlank()) {
                Text(
                    message,
                    color = if (isError) Color(0xFFB54743) else Green,
                    fontSize = DesignTokens.bodyText,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun MerchantQrImage(merchantId: String, provider: String, modifier: Modifier, description: String, cropToQr: Boolean = false) {
    val qrRows by remember(merchantId) { AppGraph.database.merchantQrDao().observe(merchantId) }
        .collectAsState(initial = emptyList())
    val encoded = qrRows.firstOrNull { it.provider == provider }?.imageBase64
    val displayBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, encoded, cropToQr) {
        value = withContext(Dispatchers.Default) {
            runCatching {
            val bytes = Base64.decode(encoded, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    ?.let { source -> (if (cropToQr) source.cropToQrForDisplay() else source).asImageBitmap() }
            }.getOrNull()
        }
    }
    val image = displayBitmap
    if (image != null) Image(image, contentDescription = description, modifier = modifier, contentScale = ContentScale.Fit, filterQuality = FilterQuality.None)
    else Box(modifier, contentAlignment = Alignment.Center) {
        Icon(Icons.Default.QrCode2, contentDescription = null, tint = Color(0xFF9AAAC0), modifier = Modifier.size(36.dp))
    }
}

@Composable
private fun AdjustmentEditor(
    title: String,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    mode: String,
    onModeChange: (String) -> Unit,
    value: String,
    onValueChange: (String) -> Unit,
    compact: Boolean = false,
) {
    Column(verticalArrangement = Arrangement.spacedBy(if (compact) 1.dp else 2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = enabled, onCheckedChange = onEnabledChange, modifier = Modifier.size(if (compact) 24.dp else 28.dp))
            Spacer(Modifier.width(3.dp))
            Text(title, color = Navy, fontSize = if (compact) DesignTokens.CompactBodyText else DesignTokens.bodyText, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
        AppSegmentedSelector(
            options = listOf(SegmentOption("FIXED", "\$"), SegmentOption("PERCENT", "%")),
            selected = mode,
            onSelected = onModeChange,
            compact = compact,
        )
        VeriFixedTextField(
            value = value,
            onValueChange = { input -> onValueChange(input.filter { it.isDigit() || (mode == "PERCENT" && (it == '.' || it == ',')) }.take(12)) },
            placeholder = if (mode == "FIXED") "Valor \$" else "Porcentaje",
            keyboardOptions = KeyboardOptions(keyboardType = if (mode == "FIXED") KeyboardType.Number else KeyboardType.Decimal),
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().then(rememberKeepFocusedFieldVisible()),
            compact = compact,
        )
    }
}

@Composable
private fun rememberKeepFocusedFieldVisible(): Modifier {
    val requester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    return Modifier
        .bringIntoViewRequester(requester)
        .onFocusChanged { focusState ->
            if (focusState.isFocused) {
                scope.launch {
                    kotlinx.coroutines.delay(200)
                    requester.bringIntoView()
                }
            }
        }
}

@Composable
private fun MerchantScreen(
    profile: UserProfile,
    demoOrders: List<OrderEntity>,
    onDemoOrdersChange: (List<OrderEntity>) -> Unit,
    catalogProducts: List<MerchantProduct>,
    catalogLoadError: String,
    onOpenCatalog: () -> Unit,
    onError: (String) -> Unit,
) {
    val isDemo = isDemoMerchant(profile)
    var chargeLines by rememberSaveable(profile.uid, stateSaver = chargeDraftLinesSaver) {
        mutableStateOf(emptyList<ChargeDraftLine>())
    }
    var busy by remember { mutableStateOf(false) }
    var qrState by remember { mutableStateOf<Triple<AndroidPaymentMethod, String, Long>?>(null) }
    var demoSharePreview by remember { mutableStateOf<String?>(null) }
    var configuredPaymentMethods by remember { mutableStateOf<List<AndroidPaymentMethod>>(emptyList()) }
    var selectedPaymentProvider by rememberSaveable { mutableStateOf("NEQUI") }
    var defaultQrProvider by rememberSaveable(profile.uid) { mutableStateOf("") }
    var customerWhatsapp by rememberSaveable(profile.uid) { mutableStateOf("") }
    var merchantWhatsapp by remember(profile.uid) { mutableStateOf("") }
    var latestOrders by remember { mutableStateOf<List<OrderEntity>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val installedWalletApps = remember(profile.uid) { detectInstalledWalletApps(context) }
    var perProductAdjustment by remember(profile.uid) { mutableStateOf(MerchantAdjustment()) }
    var perOrderAdjustment by remember(profile.uid) { mutableStateOf(MerchantAdjustment()) }
    LaunchedEffect(profile.uid, isDemo) {
        if (isDemo) {
            configuredPaymentMethods = listOf("NEQUI", "DAVIPLATA", "BRE_B").map { provider ->
                AndroidPaymentMethod(provider, "", "Cuenta de prueba", "Paula Correa")
            }
            return@LaunchedEffect
        }
        val firestore = FirebaseClients.firestore
        var linkMethods = emptyList<AndroidPaymentMethod>()
        defaultQrProvider = runCatching {
            MerchantSettingsRepository().load(profile.uid, "payment")["defaultQrProvider"] as? String ?: ""
        }.getOrDefault("")
        if (firestore != null) {
            runCatching { MerchantSettingsRepository().load(profile.uid, "fees") }.onSuccess { settings ->
                perProductAdjustment = adjustmentFromMap(settings["perProduct"])
                perOrderAdjustment = adjustmentFromMap(settings["perOrder"])
            }
            runCatching { MerchantSettingsRepository().load(profile.uid, "contact")["whatsappNumber"] as? String ?: "" }
                .onSuccess { merchantWhatsapp = it }
            linkMethods = runCatching {
                firestore.collection("payment_links").whereEqualTo("merchantId", profile.uid)
                    .whereEqualTo("defaultMode", "IN_SITU_QR").whereEqualTo("isActive", true)
                    .limit(1).get().await().documents.firstOrNull()?.let(::parsePaymentMethods).orEmpty()
            }.getOrDefault(emptyList())
        }
        val savedQrs = runCatching { MerchantQrRepository().loadAll(profile.uid) }.getOrDefault(emptyList())
        configuredPaymentMethods = mergePaymentMethods(linkMethods, savedQrs, profile.uid)
        selectedPaymentProvider = configuredPaymentMethods.firstOrNull {
            it.provider == defaultQrProvider && isWalletProviderAvailable(it.provider, installedWalletApps)
        }?.provider ?: configuredPaymentMethods.firstOrNull {
            isWalletProviderAvailable(it.provider, installedWalletApps)
        }?.provider ?: "NEQUI"
        AppGraph.payments.observeOrders(profile.uid).collect { latestOrders = it }
    }
    val amount = calculateChargeTotal(chargeLines, perProductAdjustment, perOrderAdjustment)
    val chargeIsValid = chargeLines.isNotEmpty() && chargeLines.size <= 50 && chargeLines.all { line ->
        line.catalogProductId?.isNotBlank() == true && line.name.isNotBlank() &&
            (line.unitPriceText.toLongOrNull() ?: 0L) > 0L && (line.quantityText.toIntOrNull() ?: 0) in 1..100
    }
    fun updateChargeLine(id: String, update: (ChargeDraftLine) -> ChargeDraftLine) {
        chargeLines = chargeLines.map { if (it.id == id) update(it) else it }
    }
    val keyboardVisible = rememberKeyboardVisible()
    var addProductMenuOpen by remember { mutableStateOf(false) }
    var chargeDetailsExpanded by rememberSaveable(profile.uid) { mutableStateOf(false) }
    val chargeSummary = if (chargeLines.isEmpty()) "Sin productos" else {
        val firstName = chargeLines.first().name
        val restCount = chargeLines.size - 1
        val shortName = if (firstName.length > 12) "${firstName.take(12)}…" else firstName
        "${chargeLines.size} producto${if (chargeLines.size == 1) "" else "s"} · $shortName${if (restCount > 0) " +$restCount" else ""}"
    }
    val selectedPaymentMethod = configuredPaymentMethods.find { it.provider == selectedPaymentProvider }
        ?.takeIf { isWalletProviderAvailable(it.provider, installedWalletApps) }
    val visibleOrders = if (isDemo) demoOrders else latestOrders
    val compactCharge = keyboardVisible

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA)).imePadding()
            .padding(horizontal = 12.dp, vertical = if (compactCharge) 3.dp else 8.dp),
        verticalArrangement = Arrangement.spacedBy(if (compactCharge) 4.dp else 8.dp),
    ) {
        if (!compactCharge) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Tu negocio, en orden.", color = Navy, fontSize = VeriType.ScreenTitle, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Cobra y verifica cada pedido.", color = Muted, fontSize = DesignTokens.bodyText, maxLines = 1)
                Text("${visibleOrders.count { it.paymentStatus.startsWith("VERIFIED") }} verificados · ${visibleOrders.count { it.paymentStatus == "PENDING" }} pendientes", color = Muted, fontSize = DesignTokens.bodyText, maxLines = 1)
            }
        }
        AppCard(
            modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(if (compactCharge) 9.dp else 12.dp),
                verticalArrangement = Arrangement.spacedBy(if (compactCharge) 5.dp else 7.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.QrCode2, null, tint = Color(0xFF3475D3), modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cobro rápido", color = Navy, fontWeight = FontWeight.Bold, fontSize = DesignTokens.bodyText)
                    Spacer(Modifier.weight(1f))
                    if (!compactCharge) Text("QR o WhatsApp", color = Muted, fontSize = DesignTokens.bodyText)
                }
                if (catalogLoadError.isNotBlank()) {
                    Text(catalogLoadError, color = Color(0xFFB54743), fontSize = DesignTokens.bodyText, maxLines = 2)
                }
                if (catalogProducts.isEmpty()) {
                    Text("Agrega productos para preparar un cobro.", color = Muted, fontSize = DesignTokens.bodyText)
                    AppOutlinedButton(onClick = onOpenCatalog, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Storefront, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(6.dp)); Text("Abrir Productos", fontSize = DesignTokens.bodyText, maxLines = 1)
                    }
                } else {
                    VeriSmartAccordion(
                        title = "Pedido",
                        summary = chargeSummary,
                        value = formatCop(amount),
                        valueFontSize = VeriType.Total,
                        expanded = chargeDetailsExpanded,
                        onExpandedChange = {
                            if (it) keyboardController?.hide()
                            chargeDetailsExpanded = it
                        },
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (chargeLines.isEmpty()) {
                                Text("Agrega productos del catálogo al pedido.", color = Muted, fontSize = VeriType.Supporting, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            } else {
                                Column(
                                    Modifier.fillMaxWidth().heightIn(max = 200.dp).verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    chargeLines.forEach { line ->
                                        val quantity = (line.quantityText.toIntOrNull() ?: 1).coerceIn(1, 100)
                                        Row(
                                            Modifier.fillMaxWidth().height(VeriDimens.ItemRowHeight),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(line.name, modifier = Modifier.weight(1f), color = Navy, fontSize = VeriType.Operational, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            VeriCompactAction("−", "Disminuir ${line.name}", { if (quantity > 1) updateChargeLine(line.id) { it.copy(quantityText = (quantity - 1).toString()) } }, enabled = quantity > 1)
                                            Text(quantity.toString(), modifier = Modifier.width(18.dp), color = Navy, fontSize = VeriType.Operational, textAlign = TextAlign.Center, maxLines = 1)
                                            VeriCompactAction("+", "Aumentar ${line.name}", { if (quantity < 100) updateChargeLine(line.id) { it.copy(quantityText = (quantity + 1).toString()) } }, enabled = quantity < 100)
                                            VeriCompactAction("×", "Quitar ${line.name}", { chargeLines = chargeLines.filterNot { it.id == line.id } })
                                        }
                                    }
                                }
                            }
                            Box {
                                AppOutlinedButton(enabled = chargeLines.size < 50, onClick = { addProductMenuOpen = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text("+ Agregar producto", fontSize = VeriType.Operational, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                DropdownMenu(expanded = addProductMenuOpen, onDismissRequest = { addProductMenuOpen = false }) {
                                    catalogProducts.forEach { product ->
                                        DropdownMenuItem(
                                            text = { Text(product.name, color = Navy, fontSize = VeriType.Operational, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            onClick = {
                                                chargeLines = chargeLines + ChargeDraftLine(name = product.name, unitPriceText = product.priceWithVat.toString(), catalogProductId = product.id)
                                                addProductMenuOpen = false
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (listOf("NEQUI", "DAVIPLATA", "BRE_B") + if (configuredPaymentMethods.any { it.provider == "OTHER" }) listOf("OTHER") else emptyList()).forEach { provider ->
                            val method = configuredPaymentMethods.find { it.provider == provider }
                            val walletInstalled = isWalletProviderAvailable(provider, installedWalletApps)
                            Column(
                                modifier = Modifier.weight(1f).height(if (compactCharge) 40.dp else 49.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (selectedPaymentProvider == provider) Color(0xFFEAF2FF) else Color(0xFFF5F7FA))
                                    .clickable(enabled = method != null && walletInstalled) { selectedPaymentProvider = provider }
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                paymentProviderLogo(provider)?.let { Image(painterResource(it), contentDescription = paymentProviderNames[provider], modifier = Modifier.size(if (compactCharge) 25.dp else 30.dp)) }
                                    ?: Icon(Icons.Default.QrCode2, contentDescription = paymentProviderNames[provider], tint = Muted, modifier = Modifier.size(23.dp))
                            }
                        }
                    }
                    if (configuredPaymentMethods.isEmpty() && !compactCharge) {
                        Text("Configura tus códigos QR desde Perfil.", color = Muted, fontSize = DesignTokens.bodyText, maxLines = 1)
                    }
                    VeriFixedTextField(
                        value = customerWhatsapp,
                        onValueChange = { customerWhatsapp = sanitizeColombianWhatsappInput(it) },
                        label = "WhatsApp del cliente",
                        placeholder = "3000000000",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        AppButton(
                            enabled = !busy && chargeIsValid && selectedPaymentMethod != null,
                            onClick = {
                                scope.launch {
                                    busy = true
                                    try {
                                        if (isDemo) {
                                            val method = selectedPaymentMethod ?: error("Selecciona una billetera de prueba.")
                                            val orderCode = "VP-DEMO-${System.currentTimeMillis().toString().takeLast(6)}"
                                            onDemoOrdersChange(listOf(OrderEntity(
                                                orderId = "demo-${System.currentTimeMillis()}", orderCode = orderCode, merchantId = DEMO_MERCHANT_UID,
                                                customerUid = null, customerName = "Pedido de demostración", customerPhone = "",
                                                itemsJson = serializeChargeItems(chargeLines, perProductAdjustment), totalAmount = amount,
                                                checkoutChannel = "DEMO", paymentStatus = "PENDING", deliveryStatus = "PENDING",
                                                matchedNotificationId = null, createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis(),
                                            )) + demoOrders)
                                            qrState = Triple(method, orderCode, amount)
                                        } else {
                                        val result = createInSituOrder(profile, chargeLines, selectedPaymentProvider, perProductAdjustment, perOrderAdjustment, customerWhatsapp)
                                            qrState = Triple(result.first, result.second, result.third)
                                        }
                                    } catch (exception: Exception) { onError(exception.localizedMessage ?: "No se pudo crear el cobro.") }
                                    finally { busy = false }
                                }
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            if (busy) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                            else { Icon(Icons.Default.QrCode2, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(4.dp)); Text("Mostrar QR", fontSize = DesignTokens.bodyText, maxLines = 1) }
                        }
                        AppOutlinedButton(
                            enabled = !busy && chargeIsValid,
                            onClick = {
                                scope.launch {
                                    busy = true
                                    try {
                                        if (isDemo) {
                                            val demoLink = "https://demo.veripago.local/${System.currentTimeMillis().toString().takeLast(6)}"
                                            demoSharePreview = listOf(
                                                "Para: ${customerWhatsapp.ifBlank { "número del cliente" }}",
                                                "Productos: ${chargeLines.joinToString { "${it.name} × ${it.quantityText}" }}",
                                                "Total: ${formatCop(amount)}",
                                                "Hola, completa tu pedido de prueba: $demoLink",
                                                "Este enlace no recibe pagos.",
                                            ).joinToString("\n")
                                        } else {
                                            val customerPhone = normalizeWhatsappNumber(customerWhatsapp)
                                                ?: error("Ingresa un WhatsApp de cliente válido, por ejemplo 573000000000.")
                                            val merchantPhone = normalizeWhatsappNumber(merchantWhatsapp)
                                                ?: error("Guarda primero el WhatsApp del comercio en Perfil.")
                                            val url = createShareLink(chargeLines, configuredPaymentMethods, defaultQrProvider, customerPhone)
                                            val title = if (chargeLines.size == 1) chargeLines.first().name
                                                else "${chargeLines.first().name} + ${chargeLines.size - 1} productos"
                                            val message = buildPaymentWhatsAppMessage(title, formatCop(amount), url, merchantPhone)
                                            openWhatsAppShare(context, customerPhone, message)
                                        }
                                    } catch (exception: Exception) { onError(exception.localizedMessage ?: "No se pudo crear el enlace.") }
                                    finally { busy = false }
                                }
                            },
                            modifier = Modifier.weight(1f),
                        ) { Icon(Icons.Default.Link, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(4.dp)); Text("WhatsApp", fontSize = DesignTokens.bodyText, maxLines = 1) }
                    }
                    if (!compactCharge) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, null, tint = Green, modifier = Modifier.size(13.dp)); Spacer(Modifier.width(5.dp))
                            Text(
                                "Tu dinero llega directo a tu billetera. 0% comisión de VeriPago. Nequi, DaviPlata o Bre-B pueden cobrarla; VeriPago no.",
                                color = Muted,
                                fontSize = DesignTokens.fieldLabel,
                                lineHeight = 14.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Clip,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
    qrState?.let { (method, orderCode, total) ->
        AlertDialog(
            onDismissRequest = { qrState = null },
            title = { Text("Escanea y paga", color = Navy, fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    if (isDemo) {
                        Box(Modifier.size(205.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFEAF2FF)), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.QrCode2, contentDescription = null, tint = Color(0xFF3475D3), modifier = Modifier.size(84.dp))
                                Text("DEMO · NO PAGAR", color = Color(0xFFB54743), fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    else if (method.qrImageUrl.isNotBlank()) MerchantQrImage(profile.uid, method.provider, Modifier.size(240.dp).clip(RoundedCornerShape(10.dp)), "QR de ${paymentProviderNames[method.provider] ?: "pago"}", cropToQr = true)
                    else Text("Configura el QR de tu comercio desde la web para mostrarlo aquí.", color = Muted, textAlign = TextAlign.Center, fontSize = DesignTokens.bodyText)
                    Spacer(Modifier.height(6.dp)); Text("${paymentProviderNames[method.provider] ?: method.provider} · ${method.paymentKeyLabel}", color = Muted, fontSize = DesignTokens.bodyText)
                    Spacer(Modifier.height(9.dp)); Text(orderCode, color = Muted, fontSize = DesignTokens.bodyText); Text(formatCop(total), color = Navy, fontWeight = FontWeight.Bold, fontSize = DesignTokens.bodyText)
                    Spacer(Modifier.height(6.dp)); Text(if (isDemo) "Simulación local: no se crea un cobro real." else "Esperando confirmación del pago…", color = if (isDemo) Muted else Green, fontSize = DesignTokens.bodyText)
                }
            },
            confirmButton = { AppButton(onClick = { qrState = null }) { Text("Listo", fontSize = DesignTokens.bodyText, maxLines = 1) } },
        )
    }

    demoSharePreview?.let { preview ->
        AlertDialog(
            onDismissRequest = { demoSharePreview = null },
            title = { Text("Vista previa para WhatsApp", color = Navy, fontWeight = FontWeight.Bold) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(preview, color = Muted, fontSize = DesignTokens.bodyText)
                Text("Modo demo: no se envía el mensaje ni se crea un enlace de pago.", color = Color(0xFFB54743), fontSize = DesignTokens.bodyText)
            } },
            confirmButton = { AppButton(onClick = { demoSharePreview = null }) { Text("Cerrar", fontSize = DesignTokens.bodyText, maxLines = 1) } },
        )
    }
}

@Composable
private fun MerchantCatalogScreen(
    profile: UserProfile,
    catalogProducts: List<MerchantProduct>,
    catalogLoadError: String,
    compact: Boolean,
    onProductsChanged: (List<MerchantProduct>) -> Unit,
) {
    val isDemo = isDemoMerchant(profile)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val productRepository = remember { MerchantProductRepository() }
    val adjustmentRepository = remember { MerchantSettingsRepository() }
    var catalogName by rememberSaveable(profile.uid) { mutableStateOf("") }
    var catalogPrice by rememberSaveable(profile.uid) { mutableStateOf("") }
    var catalogVatRate by rememberSaveable(profile.uid) { mutableStateOf("") }
    var catalogPriceIncludesVat by rememberSaveable(profile.uid) { mutableStateOf(false) }
    var editingProductId by rememberSaveable(profile.uid) { mutableStateOf("") }
    var savingProduct by remember { mutableStateOf(false) }
    var catalogMessage by remember { mutableStateOf("") }
    var showProducts by remember { mutableStateOf(false) }
    val productListState = rememberLazyListState()
    var perProductAdjustment by remember(profile.uid) { mutableStateOf(MerchantAdjustment()) }
    var perOrderAdjustment by remember(profile.uid) { mutableStateOf(MerchantAdjustment()) }
    var perProductEnabledDraft by rememberSaveable(profile.uid) { mutableStateOf(false) }
    var perProductModeDraft by rememberSaveable(profile.uid) { mutableStateOf("FIXED") }
    var perProductValueDraft by rememberSaveable(profile.uid) { mutableStateOf("") }
    var perOrderEnabledDraft by rememberSaveable(profile.uid) { mutableStateOf(false) }
    var perOrderModeDraft by rememberSaveable(profile.uid) { mutableStateOf("FIXED") }
    var perOrderValueDraft by rememberSaveable(profile.uid) { mutableStateOf("") }
    var savingAdjustments by remember { mutableStateOf(false) }
    var adjustmentMessage by remember { mutableStateOf("") }
    var adjustmentAccordionExpanded by rememberSaveable(profile.uid) { mutableStateOf(false) }
    val enteredPrice = catalogPrice.toLongOrNull() ?: 0L
    val vatRate = parseVatRate(catalogVatRate)
    val pricing = calculateProductPricing(enteredPrice, vatRate ?: 0.0, catalogPriceIncludesVat)
    val activeAdjustmentSummaries = buildList {
        if (perProductEnabledDraft) add("Por producto · ${if (perProductModeDraft == "FIXED") formatCop(perProductValueDraft.toDoubleOrNull()?.toLong() ?: 0L) else "${perProductValueDraft}%"}")
        if (perOrderEnabledDraft) add("Por pedido · ${if (perOrderModeDraft == "FIXED") formatCop(perOrderValueDraft.toDoubleOrNull()?.toLong() ?: 0L) else "${perOrderValueDraft}%"}")
    }
    val adjustmentSummary = activeAdjustmentSummaries.joinToString(" + ").ifBlank { "Sin ajustes" }

    LaunchedEffect(profile.uid, isDemo) {
        if (isDemo) return@LaunchedEffect
        runCatching { adjustmentRepository.load(profile.uid, "fees") }.onSuccess { settings ->
            if (settings.isNotEmpty()) {
                perProductAdjustment = adjustmentFromMap(settings["perProduct"])
                perOrderAdjustment = adjustmentFromMap(settings["perOrder"])
                perProductEnabledDraft = perProductAdjustment.enabled
                perProductModeDraft = perProductAdjustment.mode
                perProductValueDraft = if (perProductAdjustment.value == 0.0) "" else perProductAdjustment.value.toString()
                perOrderEnabledDraft = perOrderAdjustment.enabled
                perOrderModeDraft = perOrderAdjustment.mode
                perOrderValueDraft = if (perOrderAdjustment.value == 0.0) "" else perOrderAdjustment.value.toString()
            }
        }.onFailure { adjustmentMessage = "No se pudieron cargar los ajustes." }
    }
    LaunchedEffect(showProducts, catalogProducts.size) {
        if (showProducts && catalogProducts.isNotEmpty()) productListState.scrollToItem(0)
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA)).imePadding()
            .padding(horizontal = if (compact) 6.dp else 10.dp, vertical = if (compact) 0.dp else 6.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 1.dp else DesignTokens.DenseSectionSpacing),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Productos", modifier = Modifier.weight(1f), color = Navy, fontSize = VeriType.ScreenTitle, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            AppOutlinedButton(
                onClick = { showProducts = true },
                compact = compact,
            ) {
                Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Ver lista (${catalogProducts.size})", fontSize = if (compact) DesignTokens.CompactBodyText else DesignTokens.bodyText, maxLines = 1)
            }
        }
        if (!compact) Text(
            if (catalogLoadError.isNotBlank()) catalogLoadError else if (isDemo) "Modo de prueba · catálogo temporal" else "Gestión de catálogo e impuestos",
            color = if (catalogLoadError.isNotBlank()) Color(0xFFB54743) else Muted,
            fontSize = DesignTokens.fieldLabel,
            lineHeight = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        AppCard {
            Column(Modifier.fillMaxWidth().padding(if (compact) 4.dp else DesignTokens.DenseCardPadding), verticalArrangement = Arrangement.spacedBy(if (compact) 1.dp else DesignTokens.DenseSectionSpacing)) {
                if (!compact) Text(if (editingProductId.isBlank()) "Crear producto" else "Editar producto", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
                VeriFixedTextField(catalogName, { catalogName = it.take(100) }, label = "Nombre del producto", modifier = Modifier.fillMaxWidth().then(rememberKeepFocusedFieldVisible()), compact = compact)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    VeriFixedTextField(catalogPrice, { catalogPrice = it.filter(Char::isDigit).take(10) }, label = "Precio (\$)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1.35f).then(rememberKeepFocusedFieldVisible()), compact = compact)
                    VeriFixedTextField(catalogVatRate, { catalogVatRate = it.filter { char -> char.isDigit() || char == '.' || char == ',' }.take(6) }, label = "IVA (%)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f).then(rememberKeepFocusedFieldVisible()), compact = compact)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = catalogPriceIncludesVat, onCheckedChange = { catalogPriceIncludesVat = it }, modifier = Modifier.size(if (compact) 24.dp else 30.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("El precio ya incluye IVA", color = Navy, fontSize = if (compact) DesignTokens.CompactBodyText else DesignTokens.bodyText, maxLines = 1)
                }
                if (!compact) Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("Sin IVA" to pricing.beforeVat, "IVA" to pricing.vatAmount, "Con IVA" to pricing.withVat).forEach { (label, value) ->
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(label, color = Muted, fontSize = DesignTokens.fieldLabel, maxLines = 1)
                            Text(formatCop(value), color = Navy, fontSize = DesignTokens.SummaryValue, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppButton(
                        enabled = !savingProduct && catalogName.isNotBlank() && enteredPrice > 0 && vatRate != null,
                        compact = compact,
                        onClick = {
                            scope.launch {
                                savingProduct = true
                                catalogMessage = ""
                                var productSynced = true
                                runCatching {
                                    val rate = vatRate ?: error("El IVA debe ser un porcentaje entre 0 y 100.")
                                    val breakdown = calculateProductPricing(enteredPrice, rate, catalogPriceIncludesVat)
                                    val draft = MerchantProduct(
                                        id = editingProductId,
                                        name = catalogName.trim(),
                                        enteredPrice = enteredPrice,
                                        vatRate = rate,
                                        priceIncludesVat = catalogPriceIncludesVat,
                                        priceWithoutVat = breakdown.beforeVat,
                                        vatAmount = breakdown.vatAmount,
                                        priceWithVat = breakdown.withVat,
                                    )
                                    if (isDemo) {
                                        val saved = draft.copy(id = draft.id.ifBlank { "demo-${java.util.UUID.randomUUID()}" })
                                        (catalogProducts.filterNot { it.id == saved.id } + saved).sortedBy { it.name.lowercase() }
                                    } else {
                                        productSynced = productRepository.save(profile.uid, draft)
                                        if (!productSynced) PendingSyncScheduler.request(context)
                                        productRepository.load(profile.uid)
                                    }
                                }.onSuccess { updated ->
                                    onProductsChanged(updated)
                                    catalogName = ""; catalogPrice = ""; catalogVatRate = ""; catalogPriceIncludesVat = false; editingProductId = ""
                                    catalogMessage = if (isDemo || productSynced) "Producto guardado y sincronizado." else "Guardado aquí; se sincronizará al recuperar la conexión."
                                }.onFailure { catalogMessage = firestoreWriteErrorMessage(it, "guardar el producto", "No se pudo guardar el producto.") }
                                savingProduct = false
                            }
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text(if (savingProduct) "Guardando…" else if (editingProductId.isBlank()) "Guardar producto" else "Guardar cambios", fontSize = if (compact) DesignTokens.CompactBodyText else DesignTokens.bodyText, maxLines = 1) }
                    if (editingProductId.isNotBlank()) AppOutlinedButton(onClick = { editingProductId = ""; catalogName = ""; catalogPrice = ""; catalogVatRate = ""; catalogPriceIncludesVat = false }) { Text("Cancelar", fontSize = DesignTokens.bodyText, maxLines = 1) }
                }
                if (catalogMessage.isNotBlank()) Text(catalogMessage, color = if (catalogMessage.startsWith("No se pudo") || catalogMessage.startsWith("El IVA")) Color(0xFFB54743) else Green, fontSize = DesignTokens.bodyText, maxLines = 1)
            }
        }
        VeriSmartAccordion(
            title = "Ajustes del negocio",
            summary = adjustmentSummary,
            expanded = adjustmentAccordionExpanded,
            onExpandedChange = {
                if (it) keyboardController?.hide()
                adjustmentAccordionExpanded = it
            },
        ) {
            AppCard {
                Column(Modifier.fillMaxWidth().padding(DesignTokens.CompactCardPadding), verticalArrangement = Arrangement.spacedBy(DesignTokens.DenseSectionSpacing)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    AppButton(
                        enabled = !savingAdjustments,
                        onClick = {
                            scope.launch {
                                savingAdjustments = true
                                adjustmentMessage = ""
                                runCatching {
                                    val productRule = parseAdjustmentDraft(perProductEnabledDraft, perProductModeDraft, perProductValueDraft)
                                    val orderRule = parseAdjustmentDraft(perOrderEnabledDraft, perOrderModeDraft, perOrderValueDraft)
                                    val synced = if (isDemo) true else adjustmentRepository.saveAdjustments(
                                        profile.uid,
                                        mapOf("enabled" to productRule.enabled, "mode" to productRule.mode, "value" to productRule.value),
                                        mapOf("enabled" to orderRule.enabled, "mode" to orderRule.mode, "value" to orderRule.value),
                                    )
                                    perProductAdjustment = productRule
                                    perOrderAdjustment = orderRule
                                    synced
                                }.onSuccess { synced ->
                                    adjustmentMessage = if (synced) "Ajustes guardados y sincronizados." else "Guardados aquí; se sincronizarán al recuperar la conexión."
                                    if (!synced && !isDemo) PendingSyncScheduler.request(context)
                                }
                                    .onFailure { adjustmentMessage = merchantAdjustmentErrorMessage(it) }
                                savingAdjustments = false
                            }
                        },
                        modifier = Modifier,
                    ) { Text(if (savingAdjustments) "Guardando…" else "Guardar ajustes", fontSize = VeriType.Operational, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    }
                    Text("Ajuste interno sumado al total", color = Muted, fontSize = VeriType.Supporting, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(Color(0xFFF7F9FC)).padding(4.dp)) {
                            AdjustmentEditor("Por producto", perProductEnabledDraft, { perProductEnabledDraft = it }, perProductModeDraft, { perProductModeDraft = it }, perProductValueDraft, { perProductValueDraft = it }, compact)
                        }
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(Color(0xFFF7F9FC)).padding(4.dp)) {
                            AdjustmentEditor("Por pedido", perOrderEnabledDraft, { perOrderEnabledDraft = it }, perOrderModeDraft, { perOrderModeDraft = it }, perOrderValueDraft, { perOrderValueDraft = it }, compact)
                        }
                    }
                    if (adjustmentMessage.isNotBlank()) Text(adjustmentMessage, color = if (adjustmentMessage.startsWith("No se")) Color(0xFFB54743) else Green, fontSize = VeriType.Supporting, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }

    if (showProducts) AlertDialog(
        onDismissRequest = { showProducts = false },
        title = { Text("Mis productos (${catalogProducts.size})", color = Navy, fontWeight = FontWeight.Bold) },
        text = {
            if (catalogProducts.isEmpty()) Text("Aún no hay productos. Créalo en esta pantalla.", color = Muted, fontSize = DesignTokens.bodyText)
            else LazyColumn(state = productListState, modifier = Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(7.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp)) {
                items(catalogProducts, key = { it.id }) { product ->
                    AppCard {
                        Column(Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(product.name, color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.SemiBold)
                            Text("IVA ${product.vatRate}% · Sin IVA ${formatCop(product.priceWithoutVat)} · Total ${formatCop(product.priceWithVat)}", color = Muted, fontSize = DesignTokens.bodyText, lineHeight = 20.sp, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                AppOutlinedButton(onClick = {
                                    editingProductId = product.id
                                    catalogName = product.name
                                    catalogPrice = product.enteredPrice.toString()
                                    catalogVatRate = if (product.vatRate == 0.0) "" else product.vatRate.toString()
                                    catalogPriceIncludesVat = product.priceIncludesVat
                                    showProducts = false
                                }, modifier = Modifier.weight(1f)) { Text("Editar", fontSize = DesignTokens.bodyText, maxLines = 1) }
                                AppOutlinedButton(enabled = !savingProduct, onClick = {
                                    scope.launch {
                                        savingProduct = true
                                        var deleteSynced = true
                                        runCatching {
                                            if (isDemo) catalogProducts.filterNot { it.id == product.id }
                                            else { deleteSynced = productRepository.delete(profile.uid, product.id); if (!deleteSynced) PendingSyncScheduler.request(context); productRepository.load(profile.uid) }
                                        }.onSuccess { updated ->
                                            onProductsChanged(updated)
                                            catalogMessage = if (isDemo || deleteSynced) "Producto eliminado y sincronizado." else "Eliminación guardada aquí; se sincronizará al recuperar la conexión."
                                        }
                                            .onFailure { catalogMessage = firestoreWriteErrorMessage(it, "eliminar el producto", "No se pudo eliminar el producto.") }
                                        savingProduct = false
                                    }
                                }, modifier = Modifier.weight(1f)) { Text("Eliminar", color = Color(0xFFB54743), fontSize = DesignTokens.bodyText, maxLines = 1) }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { AppButton(onClick = { showProducts = false }) { Text("Cerrar", fontSize = DesignTokens.bodyText, maxLines = 1) } },
    )
}

private fun parsePaymentMethods(link: DocumentSnapshot): List<AndroidPaymentMethod> {
    val methods = (link.get("paymentMethods") as? List<*>)?.mapNotNull { item ->
        val value = item as? Map<*, *> ?: return@mapNotNull null
        val provider = value["provider"] as? String ?: return@mapNotNull null
        if (provider !in paymentProviderNames.keys) return@mapNotNull null
        val qr = value["qrImageUrl"] as? String ?: return@mapNotNull null
        if (qr.isBlank()) return@mapNotNull null
        AndroidPaymentMethod(provider, qr, value["paymentKeyLabel"] as? String ?: "", value["beneficiaryName"] as? String ?: "")
    }.orEmpty()
    if (methods.isNotEmpty()) return methods
    val legacyQr = link.getString("qrImageUrl").orEmpty()
    if (legacyQr.isBlank()) return emptyList()
    val legacyProvider = link.getString("paymentProvider")?.takeIf { it in paymentProviderNames.keys } ?: "OTHER"
    return listOf(AndroidPaymentMethod(legacyProvider, legacyQr, link.getString("paymentKeyLabel").orEmpty(), link.getString("beneficiaryName").orEmpty()))
}

private fun mergePaymentMethods(
    configured: List<AndroidPaymentMethod>,
    savedQrs: List<MerchantQrEntity>,
    merchantId: String,
): List<AndroidPaymentMethod> {
    val qrMethods = savedQrs.map { qr ->
        AndroidPaymentMethod(
            provider = qr.provider,
            qrImageUrl = "veripagoqr://$merchantId/${qr.provider}",
            paymentKeyLabel = qr.paymentKeyLabel,
            beneficiaryName = qr.beneficiaryName,
        )
    }
    val qrProviders = qrMethods.mapTo(hashSetOf()) { it.provider }
    return (configured.filterNot { it.provider in qrProviders } + qrMethods)
        .distinctBy { it.provider }
        .take(3)
}

private fun qrUploadErrorMessage(exception: Throwable): String {
    val message = generateSequence(exception) { it.cause }.mapNotNull { it.localizedMessage }.firstOrNull().orEmpty()
    return when {
        message.contains("debe ser una imagen", ignoreCase = true) || message.contains("debe pesar menos", ignoreCase = true) || message.contains("demasiado grande", ignoreCase = true) -> message
        else -> "No se pudo guardar el QR. Se conservaron tus datos para volver a intentarlo."
    }
}

private suspend fun createInSituOrder(
    profile: UserProfile,
    lines: List<ChargeDraftLine>,
    provider: String,
    perProductAdjustment: MerchantAdjustment,
    perOrderAdjustment: MerchantAdjustment,
    customerPhone: String,
): Triple<AndroidPaymentMethod, String, Long> = withContext(Dispatchers.IO) {
    val firestore = FirebaseClients.firestore ?: error("Conéctate a internet para registrar este cobro.")
    val qr = MerchantQrRepository().loadAll(profile.uid).firstOrNull { it.provider == provider }
        ?: error("Carga el QR de ${paymentProviderNames[provider] ?: "esta billetera"} desde Perfil.")
    val paymentMethod = AndroidPaymentMethod(
        provider = qr.provider,
        qrImageUrl = "veripagoqr://${profile.uid}/${qr.provider}",
        paymentKeyLabel = qr.paymentKeyLabel,
        beneficiaryName = qr.beneficiaryName,
    )
    val items = lines.map { line ->
        val quantity = line.quantityText.toIntOrNull()?.coerceIn(1, 100) ?: error("Revisa la cantidad de cada producto.")
        val unitPrice = adjustedUnitPrice(line.unitPriceText.toLongOrNull() ?: error("Revisa el precio del producto."), perProductAdjustment)
        mapOf("id" to line.catalogProductId.orEmpty(), "name" to line.name.trim(), "qty" to quantity, "unitPrice" to unitPrice, "subtotal" to unitPrice * quantity)
    }
    val total = calculateChargeTotal(lines, perProductAdjustment, perOrderAdjustment)
    require(total > 0L) { "El total del cobro debe ser mayor que cero." }
    val orderRef = firestore.collection("orders").document()
    val orderCode = "VP-${java.util.UUID.randomUUID().toString().replace("-", "").take(8).uppercase(Locale.ROOT)}"
    orderRef.set(mapOf(
        "orderId" to orderRef.id,
        "orderCode" to orderCode,
        "merchantId" to profile.uid,
        "customerUid" to null,
        "customerName" to "Cliente en mostrador",
        "customerPhone" to customerPhone,
        "items" to items,
        "totalAmount" to total,
        "checkoutChannel" to "MOBILE_IN_SITU_QR",
        "paymentProvider" to provider,
        "paymentStatus" to "PENDING",
        "deliveryStatus" to "PENDING_DELIVERY",
        "matchedNotificationId" to null,
        "deliveredItemIndexes" to emptyList<Int>(),
        "createdAt" to FieldValue.serverTimestamp(),
        "serverUpdatedAt" to FieldValue.serverTimestamp(),
    )).await()
    Triple(paymentMethod, orderCode, total)
}

private suspend fun createShareLink(
    lines: List<ChargeDraftLine>,
    paymentMethods: List<AndroidPaymentMethod>,
    defaultQrProvider: String,
    customerPhone: String,
): String = withContext(Dispatchers.IO) {
    val functions = FirebaseClients.functions ?: error("Cloud Functions no está disponible.")
    val configuredMethods = paymentMethods
        .filter { it.qrImageUrl.isNotBlank() }
        .distinctBy { it.provider }
        .sortedBy { it.provider != defaultQrProvider }
    if (configuredMethods.isEmpty()) error("Carga al menos un QR desde Perfil antes de compartir el cobro.")
    val primaryMethod = configuredMethods.first()
    val productNames = lines.map { it.name.trim() }
    val title = if (productNames.size == 1) productNames.first() else "${productNames.first()} + ${productNames.size - 1} productos"
    val slug = "pedido-${java.util.UUID.randomUUID().toString().take(10)}"
    val result = functions.getHttpsCallable("createPaymentLink").call(mapOf(
        "slug" to slug,
        "title" to title.take(100),
        "defaultMode" to "WHATSAPP_LINK",
        "schemaJson" to mapOf("products" to lines.map { line ->
            mapOf("id" to line.id, "name" to line.name.trim(), "unitPrice" to line.unitPriceText.toLong(), "defaultQty" to line.quantityText.toInt())
        }, "captureCustomerInfo" to false),
        "customerPhone" to customerPhone,
        "paymentProvider" to primaryMethod.provider,
        "paymentMethods" to configuredMethods.map { method -> mapOf(
            "provider" to method.provider,
            "qrImageUrl" to method.qrImageUrl,
            "paymentKeyLabel" to method.paymentKeyLabel,
            "beneficiaryName" to method.beneficiaryName,
        ) },
    )).await().data as Map<*, *>
        "https://veripago-9cda6.web.app/VeriPago/${result["slug"]}"
}

private fun serializeChargeItems(lines: List<ChargeDraftLine>, perProduct: MerchantAdjustment): String = lines.joinToString(prefix = "[", postfix = "]") { line ->
    val safeName = line.name.trim().replace("\\", "\\\\").replace("\"", "\\\"")
    val quantity = line.quantityText.toIntOrNull()?.coerceIn(1, 100) ?: 1
    val unitPrice = adjustedUnitPrice(line.unitPriceText.toLongOrNull() ?: 0L, perProduct)
    "{\"name\":\"$safeName\",\"qty\":$quantity,\"unitPrice\":$unitPrice,\"subtotal\":${unitPrice * quantity}}"
}

internal fun normalizeWhatsappNumber(raw: String): String? {
    val digits = raw.filter(Char::isDigit)
    return when {
        digits.length == 10 && digits.startsWith('3') -> "+57$digits"
        digits.length == 12 && digits.startsWith("57") && digits[2] == '3' -> "+$digits"
        else -> null
    }
}

internal fun sanitizeColombianWhatsappInput(raw: String): String {
    val digits = raw.filter(Char::isDigit)
    return if (digits.length > 10 && digits.startsWith("57")) digits.drop(2).take(10)
    else digits.take(10)
}

internal fun formatColombianWhatsappNumber(raw: String): String {
    val digits = raw.filter(Char::isDigit)
    val nationalNumber = when {
        digits.length == 12 && digits.startsWith("57") -> digits.drop(2)
        digits.length == 10 && digits.startsWith('3') -> digits
        else -> return raw
    }
    return nationalNumber
}

private const val NEQUI_PACKAGE = "com.nequi.MobileApp"
private const val DAVIPLATA_PACKAGE = "com.davivienda.daviplataapp"

private fun detectInstalledWalletApps(context: android.content.Context): Set<String> =
    setOf(NEQUI_PACKAGE, DAVIPLATA_PACKAGE).filterTo(mutableSetOf()) { packageName ->
        runCatching { context.packageManager.getPackageInfo(packageName, 0) }.isSuccess
    }

internal fun isWalletProviderAvailable(provider: String, installedApps: Set<String>): Boolean = when (provider) {
    "NEQUI" -> NEQUI_PACKAGE in installedApps
    "DAVIPLATA" -> DAVIPLATA_PACKAGE in installedApps
    // Bre-B is a transfer rail available inside supported wallet apps, not a standalone app.
    "BRE_B" -> NEQUI_PACKAGE in installedApps || DAVIPLATA_PACKAGE in installedApps
    else -> true
}

private suspend fun uploadAndSaveWalletQr(
    context: android.content.Context,
    profile: UserProfile,
    provider: String,
    uri: Uri,
): Pair<List<AndroidPaymentMethod>, Boolean> = withContext(Dispatchers.IO) {
    val contentType = context.contentResolver.getType(uri)?.lowercase(Locale.ROOT)
        ?.takeIf { it in setOf("image/png", "image/jpeg", "image/webp") }
        ?: error("El QR debe ser una imagen PNG, JPEG o WebP.")
    val size = runCatching { context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L }.getOrDefault(-1L)
    if (size >= 2L * 1024 * 1024) error("La imagen del QR debe pesar menos de 2 MB.")
    val source = context.contentResolver.openInputStream(uri)?.use(BitmapFactory::decodeStream)
        ?: error("No se pudo leer la imagen seleccionada.")
    val scale = minOf(1.0, 900.0 / maxOf(source.width, source.height))
    val targetWidth = (source.width * scale).toInt().coerceAtLeast(1)
    val targetHeight = (source.height * scale).toInt().coerceAtLeast(1)
    val normalized = if (targetWidth == source.width && targetHeight == source.height) source
        else Bitmap.createScaledBitmap(source, targetWidth, targetHeight, false)
    val png = java.io.ByteArrayOutputStream().use { output ->
        if (!normalized.compress(Bitmap.CompressFormat.PNG, 100, output)) error("No se pudo preparar la imagen QR.")
        output.toByteArray()
    }
    val encoded = Base64.encodeToString(png, Base64.NO_WRAP)
    if (encoded.length > 750_000) error("La imagen del QR es demasiado grande. Elige una imagen más pequeña.")

    val qrRepository = MerchantQrRepository()
    val link = FirebaseClients.firestore?.let { firestore ->
        runCatching {
            firestore.collection("payment_links").whereEqualTo("merchantId", profile.uid)
                .whereEqualTo("defaultMode", "IN_SITU_QR").whereEqualTo("isActive", true).limit(1).get().await().documents.firstOrNull()
        }.getOrNull()
    }
    val existingMethods = link?.let(::parsePaymentMethods).orEmpty().ifEmpty {
        qrRepository.loadAll(profile.uid).map { saved ->
            AndroidPaymentMethod(saved.provider, "veripagoqr://${profile.uid}/${saved.provider}", saved.paymentKeyLabel, saved.beneficiaryName)
        }
    }
    val prior = existingMethods.find { it.provider == provider }
    val method = AndroidPaymentMethod(
        provider = provider,
        qrImageUrl = "veripagoqr://${profile.uid}/$provider",
        paymentKeyLabel = prior?.paymentKeyLabel?.ifBlank { "QR ${paymentProviderNames[provider]}" } ?: "QR ${paymentProviderNames[provider]}",
        beneficiaryName = prior?.beneficiaryName?.ifBlank { profile.displayName } ?: profile.displayName,
    )
    val retainedMethods = existingMethods.filterNot { it.provider == provider }.toMutableList()
    if (retainedMethods.size >= 3) {
        val otherIndex = retainedMethods.indexOfFirst { it.provider == "OTHER" }
        if (otherIndex >= 0) retainedMethods.removeAt(otherIndex)
        else error("Ya configuraste tres billeteras. Cambia uno de esos QR para continuar.")
    }
    val methods = retainedMethods + method
    val synced = qrRepository.save(profile.uid, MerchantQrDraft(
        provider = provider,
        contentType = "image/png",
        imageBase64 = encoded,
        paymentKeyLabel = method.paymentKeyLabel,
        beneficiaryName = method.beneficiaryName,
    ))
    if (!synced) PendingSyncScheduler.request(context)
    methods to synced
}

private fun openWhatsAppShare(context: android.content.Context, phone: String, message: String) {
    val uri = Uri.parse("https://wa.me/${phone.filter(Char::isDigit)}?text=${Uri.encode(message)}")
    val installedPackages = listOf("com.whatsapp", "com.whatsapp.w4b").filter { packageName ->
        runCatching { context.packageManager.getPackageInfo(packageName, 0) }.isSuccess
    }
    if (installedPackages.isEmpty()) error("Instala WhatsApp o WhatsApp Business para compartir el enlace.")
    val targets = installedPackages.map { packageName ->
        Intent(Intent.ACTION_VIEW, uri).setPackage(packageName)
    }
    if (targets.size == 1) {
        context.startActivity(targets.single())
    } else {
        val chooser = Intent.createChooser(targets.first(), "Enviar con WhatsApp")
        chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, targets.drop(1).toTypedArray())
        context.startActivity(chooser)
    }
}

@Composable
private fun OrdersScreen(profile: UserProfile, demoOrders: List<OrderEntity>, onDemoOrdersChange: (List<OrderEntity>) -> Unit) {
    val isDemo = isDemoMerchant(profile)
    val context = LocalContext.current
    val ordersFlow = if (profile.role == "COMERCIANTE" && !isDemo) AppGraph.payments.observeOrders(profile.uid) else kotlinx.coroutines.flow.flowOf(emptyList<OrderEntity>())
    val observedOrders by ordersFlow.collectAsState(initial = emptyList())
    val orders = if (isDemo) demoOrders else observedOrders
    val scope = rememberCoroutineScope()
    var orderToRemove by remember { mutableStateOf<OrderEntity?>(null) }
    var removalError by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Color(0xFFF5F7FA)).padding(18.dp)) {
        if (isDemo) DemoNotice()
        if (removalError.isNotBlank()) AdminInlineError(removalError)
        Text("PEDIDOS Y ENTREGAS", color = Color(0xFF3473CC), fontSize = DesignTokens.bodyText, letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp)); Text("Trazabilidad", color = Navy, fontSize = VeriType.ScreenTitle, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(13.dp))
        if (orders.isEmpty()) EmptyCard("Tus pedidos aparecerán aquí cuando se sincronicen.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(orders, key = { it.orderId }) { order ->
                OrderCard(
                    order,
                    onItemDelivered = if (profile.role == "COMERCIANTE") ({ index ->
                        if (isDemo) onDemoOrdersChange(demoOrders.map {
                            if (it.orderId == order.orderId) {
                                val indexes = runCatching {
                                    val json = org.json.JSONArray(it.deliveredItemIndexesJson)
                                    (0 until json.length()).map { position -> json.optInt(position) }.toMutableSet()
                                }.getOrDefault(mutableSetOf())
                                indexes += index
                                it.copy(deliveredItemIndexesJson = org.json.JSONArray(indexes.sorted()).toString())
                            } else it
                        }) else scope.launch { AppGraph.payments.markItemDelivered(order.orderId, index); PendingSyncScheduler.request(context) }
                    }) else null,
                    onOrderDelivered = if (profile.role == "COMERCIANTE") ({
                        if (isDemo) onDemoOrdersChange(demoOrders.map { if (it.orderId == order.orderId) it.copy(deliveryStatus = "DELIVERED") else it })
                        else scope.launch { AppGraph.payments.markDelivered(order.orderId); PendingSyncScheduler.request(context) }
                    }) else null,
                    onRemoveOrder = if (profile.role == "COMERCIANTE" && order.paymentStatus == "PENDING") ({ orderToRemove = order }) else null,
                )
            }
        }
    }
    orderToRemove?.let { order ->
        AlertDialog(
            onDismissRequest = { orderToRemove = null },
            title = { Text("Retirar pedido", color = Navy, fontWeight = FontWeight.Bold) },
            text = { Text("El pedido ${order.orderCode} dejará de aparecer y el enlace de pago quedará cancelado. ¿Quieres continuar?", color = Muted) },
            dismissButton = { TextButton(onClick = { orderToRemove = null }) { Text("Conservar") } },
            confirmButton = {
                TextButton(onClick = {
                    orderToRemove = null
                    if (isDemo) onDemoOrdersChange(demoOrders.filterNot { it.orderId == order.orderId })
                    else scope.launch {
                        removalError = ""
                        runCatching { AppGraph.payments.removeOrder(order.orderId) }
                            .onFailure { removalError = it.localizedMessage ?: "No se pudo retirar el pedido. Inténtalo de nuevo." }
                    }
                }) { Text("Retirar pedido", color = Color(0xFFB54743)) }
            },
        )
    }
}

@Composable
private fun ListenerStatusScreen(
    isDemo: Boolean = false,
    allowed: Boolean,
    onOpenSettings: () -> Boolean,
) {
    val context = LocalContext.current
    var settingsError by remember { mutableStateOf(false) }
    val captures by remember { AppGraph.database.notificationDao().observeAll() }
        .collectAsState(initial = emptyList())
    Column(
        Modifier.fillMaxSize().background(Color(0xFFF5F7FA)).padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (isDemo) DemoNotice()
        Text("CELULAR RECEPTOR", color = Color(0xFF3473CC), fontSize = DesignTokens.bodyText, letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold)
        Text("Confirmación bancaria", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
        AppCard {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.NotificationsActive, null, tint = if (allowed) Green else Color(0xFFB77C36)); Spacer(Modifier.width(10.dp)); Column { Text(if (allowed) "Permiso activado" else "Permiso pendiente", color = Navy, fontWeight = FontWeight.Bold, fontSize = DesignTokens.bodyText); Text("Acceso a notificaciones de pago", color = Muted, fontSize = DesignTokens.bodyText) } }
                Text("VeriPago solo lee el texto de las notificaciones de abonos. Nunca solicita claves ni acceso dentro de tu banco.", color = Muted, fontSize = DesignTokens.bodyText, lineHeight = 20.sp)
                if (isDemo) Text("La demostración no solicita ni modifica permisos del teléfono.", color = Muted, fontSize = DesignTokens.bodyText)
                else {
                    Button(onClick = { settingsError = !onOpenSettings() }, modifier = Modifier.fillMaxWidth()) { Text(if (allowed) "Administrar permiso" else "Activar escucha bancaria") }
                    if (allowed) OutlinedButton(onClick = { startPaymentListener(context) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.NotificationsActive, null); Spacer(Modifier.width(6.dp)); Text("Reanudar escucha") }
                    if (settingsError) Text("No se pudieron abrir los ajustes del teléfono.", color = Color(0xFFB54743), fontSize = DesignTokens.bodyText)
                }
            }
        }
        AppCard {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Billeteras compatibles", color = Navy, fontWeight = FontWeight.Bold, fontSize = DesignTokens.bodyText)
                Text("Nequi · Daviplata · Bre-B", color = Muted, fontSize = DesignTokens.bodyText)
                Text("Las reglas se actualizan automáticamente y quedan disponibles sin conexión.", color = Muted, fontSize = DesignTokens.bodyText)
            }
        }
        AppCard {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Últimas capturas reales", color = Navy, fontWeight = FontWeight.Bold, fontSize = DesignTokens.bodyText)
                if (captures.isEmpty()) {
                    Text("Todavía no hay notificaciones capturadas.", color = Muted, fontSize = DesignTokens.bodyText)
                } else {
                    captures.take(5).forEachIndexed { index, capture ->
                        if (index > 0) HorizontalDivider(color = Color(0xFFE0E7F0))
                        val wallet = when (capture.sourcePackage) {
                            BankParserRuleConfig.NEQUI_PACKAGE -> "Nequi"
                            BankParserRuleConfig.DAVIPLATA_PACKAGE -> "DaviPlata"
                            else -> capture.sourcePackage
                        }
                        val status = when (capture.status) {
                            "MATCHED" -> "Pago conciliado"
                            "NEEDS_REVIEW" -> "Requiere revisión"
                            else -> "Sin coincidencia"
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(wallet, color = Navy, fontWeight = FontWeight.SemiBold, fontSize = DesignTokens.bodyText, modifier = Modifier.weight(1f))
                                Text(status, color = if (capture.status == "MATCHED") Green else Color(0xFFB77C36), fontSize = DesignTokens.fieldLabel)
                            }
                            Text(
                                capture.extractedAmount?.let(::formatCop) ?: "Monto no incluido en la notificación",
                                color = Navy,
                                fontSize = DesignTokens.bodyText,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                if (capture.extractedSender.isBlank()) "Remitente no incluido" else capture.extractedSender,
                                color = Muted,
                                fontSize = DesignTokens.fieldLabel,
                            )
                            Text(capture.rawTextMasked, color = Muted, fontSize = DesignTokens.fieldLabel, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoNotice() {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5E6)), shape = RoundedCornerShape(12.dp)) {
        Text(
            "PERFIL DE DEMOSTRACIÓN · No guarda datos ni procesa pagos reales.",
            color = Color(0xFF855E23),
            fontSize = DesignTokens.bodyText,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth().padding(10.dp),
        )
    }
}

@Composable
private fun AdminScreen() {
    val repository = remember { AdminRepository() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var voiceTestState by remember { mutableStateOf(VoiceTestState.INITIALIZING) }
    val voiceConfirmation = remember(context) { VoiceConfirmationEngine(context) { voiceTestState = it } }
    DisposableEffect(voiceConfirmation) { onDispose { voiceConfirmation.release() } }
    var overview by remember { mutableStateOf<AdminOverview?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var orderToRemove by remember { mutableStateOf<AdminOrderItem?>(null) }
    fun refresh() {
        scope.launch {
            loading = true
            error = ""
            runCatching { repository.loadOverview() }
                .onSuccess { overview = it }
                .onFailure { error = it.localizedMessage ?: "No se pudo cargar el resumen." }
            loading = false
        }
    }
    LaunchedEffect(Unit) { refresh() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA)).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        item {
            Column(Modifier.padding(top = 16.dp, bottom = 2.dp)) {
                Text("CONSOLA DE PLATAFORMA", color = Color(0xFF3473CC), fontSize = DesignTokens.bodyText, letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text("Todo conectado.", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
                Text("Monitorea la operación de VeriPago.", color = Muted, fontSize = DesignTokens.bodyText)
            }
        }
        if (error.isNotBlank()) item { AdminInlineError(error) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniMetric("Volumen verificado", formatCop(overview?.verifiedVolume ?: 0L), Green, Modifier.weight(1f))
                MiniMetric("Pagos conciliados", "${overview?.reconciledPayments ?: 0}", Color(0xFF3473CC), Modifier.weight(1f))
            }
        }
        item {
            MiniMetric("Comercios registrados", "${overview?.merchantsRegistered ?: 0}", Color(0xFF8057D9), Modifier.fillMaxWidth())
        }
        item {
            AdminVoiceTestCard(voiceTestState, voiceConfirmation::announceTest)
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Actividad reciente", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
                    Text("Operación global de VeriPago.", color = Muted, fontSize = DesignTokens.bodyText)
                }
                TextButton(onClick = { refresh() }) { Text("Actualizar", fontSize = DesignTokens.bodyText) }
            }
        }
        if (loading && overview == null) item { Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
        val recentOrders = overview?.orders.orEmpty()
        if (!loading && recentOrders.isEmpty()) item { EmptyCard("Todavía no hay pedidos registrados.") }
        items(recentOrders, key = { it.id }) { order -> AdminOrderRow(order, onRemove = { orderToRemove = order }) }
    }
    orderToRemove?.let { order ->
        AlertDialog(
            onDismissRequest = { orderToRemove = null },
            title = { Text("Retirar pedido", color = Navy, fontWeight = FontWeight.Bold) },
            text = { Text("El pedido ${order.orderCode} desaparecerá de la operación y su enlace quedará cancelado. El historial de pago se conserva. ¿Continuar?", color = Muted) },
            dismissButton = { TextButton(onClick = { orderToRemove = null }) { Text("Cancelar") } },
            confirmButton = {
                TextButton(onClick = {
                    orderToRemove = null
                    scope.launch {
                        error = ""
                        runCatching { AppGraph.payments.removeOrder(order.id) }
                            .onSuccess { refresh() }
                            .onFailure { error = it.localizedMessage ?: "No se pudo retirar el pedido. Inténtalo de nuevo." }
                    }
                }) { Text("Retirar pedido", color = Color(0xFFB54743)) }
            },
        )
    }
}

@Composable
private fun AdminVoiceTestCard(state: VoiceTestState, onTest: () -> Unit) {
    AppCard {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VolumeUp, null, tint = Color(0xFF3475D3))
                Spacer(Modifier.width(8.dp))
                Text("Prueba de texto a voz", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
            }
            Text("Escucha cómo suena el aviso de VeriPago. Es una prueba de voz, no un pago real.", color = Muted, fontSize = DesignTokens.bodyText, lineHeight = 20.sp)
            Button(onClick = onTest, enabled = state != VoiceTestState.SPEAKING, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.VolumeUp, contentDescription = null)
                Spacer(Modifier.width(7.dp))
                Text(if (state == VoiceTestState.SPEAKING) "Reproduciendo…" else "Probar texto a voz")
            }
            Text(
                voiceTestStatusMessage(state),
                color = when (state) {
                    VoiceTestState.ERROR -> Color(0xFFB54743)
                    VoiceTestState.COMPLETED -> Green
                    else -> Muted
                },
                fontSize = DesignTokens.fieldLabel,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AdminRulesScreen() {
    val repository = remember { AdminRepository() }
    val scope = rememberCoroutineScope()
    var sampleText by rememberSaveable { mutableStateOf("Te llegaron $15.000 de Maria Perez") }
    var amountRegex by rememberSaveable { mutableStateOf("(?i)(?:lleg(?:ó|o|aron)|recibiste)\\s*\\$?\\s*([0-9][0-9.,]*)") }
    var senderRegex by rememberSaveable { mutableStateOf("(?i)(?:de|remitente)\\s*[:\\-]?\\s*([A-ZÁÉÍÓÚÑ][A-ZÁÉÍÓÚÑa-záéíóúñ ]{2,60})") }
    var walletName by rememberSaveable { mutableStateOf("") }
    var editingRuleId by rememberSaveable { mutableStateOf("") }
    var isActive by rememberSaveable { mutableStateOf(false) }
    var walletMenuOpen by remember { mutableStateOf(false) }
    var parsedText by remember { mutableStateOf<String?>(null) }
    var rules by remember { mutableStateOf<List<AdminRule>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    fun refresh() {
        scope.launch {
            loading = true
            runCatching { repository.loadRules() }
                .onSuccess { rules = it }
                .onFailure { error = it.localizedMessage ?: "No se pudieron cargar las reglas." }
            loading = false
        }
    }
    LaunchedEffect(Unit) { refresh() }
    val selectedPackage = walletName.takeIf { it.isNotBlank() }
        ?.let { runCatching { BankParserRuleConfig.packageFor(it) }.getOrNull() }.orEmpty()
    val newRule = editingRuleId.isBlank()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA)).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        item {
            Column(Modifier.padding(top = 16.dp, bottom = 2.dp)) {
                Text("REGLAS REGEX", color = Color(0xFF3473CC), fontSize = DesignTokens.bodyText, letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp)); Text("Reglas bancarias", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
                Text("Prueba las expresiones antes de sincronizarlas.", color = Muted, fontSize = DesignTokens.bodyText)
            }
        }
        if (error.isNotBlank()) item { AdminInlineError(error) }
        item {
            AppCard {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Box {
                        OutlinedButton(onClick = { walletMenuOpen = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(walletName.ifBlank { "Seleccionar billetera" }, fontSize = DesignTokens.bodyText)
                        }
                        DropdownMenu(expanded = walletMenuOpen, onDismissRequest = { walletMenuOpen = false }) {
                            BankParserRuleConfig.walletNames.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = { walletName = option; walletMenuOpen = false },
                                )
                            }
                        }
                    }
                    Text(
                        text = if (selectedPackage.isBlank()) "Paquete Android: se asigna al elegir la billetera."
                        else "Paquete Android: $selectedPackage",
                        color = Muted,
                        fontSize = DesignTokens.bodyText,
                    )
                    VeriFixedTextField(sampleText, { sampleText = it }, label = "Texto de notificación", modifier = Modifier.fillMaxWidth())
                    VeriFixedTextField(amountRegex, { amountRegex = it }, label = "Expresión para monto", modifier = Modifier.fillMaxWidth())
                    VeriFixedTextField(senderRegex, { senderRegex = it }, label = "Expresión para remitente", modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isActive,
                            onCheckedChange = { isActive = it },
                            enabled = !newRule,
                        )
                        Column {
                            Text("Regla activa", color = Navy, fontSize = DesignTokens.bodyText)
                            Text(
                                if (newRule) "Las reglas nuevas se guardan desactivadas."
                                else "Actívala solo después de revisar una notificación real.",
                                color = Muted,
                                fontSize = DesignTokens.bodyText,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            parsedText = try {
                                BankParserRuleConfig.requireValid(walletName, amountRegex, senderRegex)
                                val rule = BankRuleEntity("preview", walletName, selectedPackage, amountRegex, senderRegex, false, 0L)
                                val parsed = BankNotificationParser.parse(sampleText, rule)
                                if (parsed == null) "Sin coincidencia" else "Monto: ${formatCop(parsed.amount)} · Remitente: ${parsed.sender.ifBlank { "Sin coincidencia" }}"
                            } catch (failure: IllegalArgumentException) { failure.message ?: "Revisa la regla." }
                        }, modifier = Modifier.weight(1f)) { Text("Probar reglas", fontSize = DesignTokens.bodyText) }
                        Button(enabled = !saving && walletName.isNotBlank(), onClick = {
                            scope.launch {
                                saving = true; error = ""
                                runCatching {
                                    repository.saveRule(
                                        AdminRule(
                                            id = editingRuleId,
                                            walletName = walletName,
                                            androidPackage = selectedPackage,
                                            amountRegex = amountRegex.trim(),
                                            senderRegex = senderRegex.trim(),
                                            isActive = isActive,
                                        ),
                                    )
                                }
                                    .onSuccess {
                                        parsedText = if (newRule) "Regla guardada desactivada. Revísala con una notificación real antes de activarla."
                                        else "Cambios guardados."
                                        editingRuleId = ""
                                        isActive = false
                                        refresh()
                                    }
                                    .onFailure { error = it.localizedMessage ?: "No se pudo guardar la regla." }
                                saving = false
                            }
                        }, modifier = Modifier.weight(1f)) { Text(if (saving) "Guardando…" else if (newRule) "Guardar inactiva" else "Guardar cambios", fontSize = DesignTokens.bodyText) }
                    }
                    if (!newRule) {
                        TextButton(onClick = {
                            editingRuleId = ""
                            walletName = ""
                            amountRegex = "(?i)(?:lleg(?:ó|o|aron)|recibiste)\\s*\\$?\\s*([0-9][0-9.,]*)"
                            senderRegex = "(?i)(?:de|remitente)\\s*[:\\-]?\\s*([A-ZÁÉÍÓÚÑ][A-ZÁÉÍÓÚÑa-záéíóúñ ]{2,60})"
                            isActive = false
                            parsedText = null
                        }) { Text("Nueva regla", fontSize = DesignTokens.bodyText) }
                    }
                    parsedText?.let { Text(it, color = if (it.startsWith("Regex") || it.startsWith("La expresión") || it.startsWith("Selecciona")) Color(0xFFB54747) else Navy, fontSize = DesignTokens.bodyText) }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Reglas guardadas", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
                TextButton(onClick = { refresh() }) { Text("Actualizar", fontSize = DesignTokens.bodyText) }
            }
        }
        if (loading && rules.isEmpty()) item { Box(Modifier.fillMaxWidth().padding(18.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
        if (!loading && rules.isEmpty()) item { EmptyCard("Todavía no hay reglas bancarias guardadas.") }
        items(rules, key = { it.id }) { rule ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(13.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(if (rule.isActive) Green else Muted))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(rule.walletName.ifBlank { "Billetera sin configurar" }, color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.SemiBold)
                        Text(rule.androidPackage.ifBlank { "Paquete por configurar" }, color = Muted, fontSize = DesignTokens.bodyText)
                        Text("Monto: ${rule.amountRegex}", color = Muted, fontSize = DesignTokens.bodyText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Remitente: ${rule.senderRegex.ifBlank { "No configurado" }}", color = Muted, fontSize = DesignTokens.bodyText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(if (rule.isActive) "Activa" else "Desactivada", color = if (rule.isActive) Green else Muted, fontSize = DesignTokens.bodyText)
                        TextButton(onClick = {
                            editingRuleId = rule.id
                            walletName = BankParserRuleConfig.walletFor(rule.walletName, rule.androidPackage).orEmpty()
                            amountRegex = rule.amountRegex
                            senderRegex = rule.senderRegex
                            isActive = rule.isActive
                            parsedText = null
                        }) { Text("Editar", fontSize = DesignTokens.bodyText) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersScreen(currentUser: UserProfile) {
    val repository = remember { AdminRepository() }
    val scope = rememberCoroutineScope()
    var users by remember { mutableStateOf<List<UserProfile>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var savingUid by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf("") }
    fun refresh() {
        scope.launch {
            loading = true; error = ""
            runCatching { repository.loadUsers() }
                .onSuccess { users = it }
                .onFailure { error = it.localizedMessage ?: "No se pudieron cargar los usuarios." }
            loading = false
        }
    }
    LaunchedEffect(Unit) { refresh() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA)).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("USUARIOS", color = Color(0xFF3473CC), fontSize = DesignTokens.bodyText, letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp)); Text("Perfiles registrados", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
                    Text("Asigna el rol correcto para cada cuenta.", color = Muted, fontSize = DesignTokens.bodyText)
                }
                TextButton(onClick = { refresh() }) { Text("Actualizar", fontSize = DesignTokens.bodyText) }
            }
        }
        if (error.isNotBlank()) item { AdminInlineError(error) }
        if (loading && users.isEmpty()) item { Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
        if (!loading && users.isEmpty()) item { EmptyCard("No hay perfiles registrados.") }
        items(users, key = { it.uid }) { user ->
            AdminUserCard(user, currentUser.uid, savingUid == user.uid) { role ->
                scope.launch {
                    savingUid = user.uid; error = ""
                    runCatching { repository.updateRole(user.uid, role) }
                        .onSuccess { refresh() }
                        .onFailure { error = it.localizedMessage ?: "No se pudo actualizar el rol." }
                    savingUid = null
                }
            }
        }
    }
}

@Composable
private fun AdminUserCard(user: UserProfile, currentUid: String, saving: Boolean, onRoleChange: (String) -> Unit) {
    var expanded by remember(user.uid) { mutableStateOf(false) }
    AppCard {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RoleAvatar(
                photoUrl = user.photoUrl,
                displayName = user.displayName,
                role = user.role,
                size = 42.dp,
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(user.displayName.ifBlank { "Usuario VeriPago" }, color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(user.email, color = Muted, fontSize = DesignTokens.bodyText, maxLines = 1)
            }
            Box {
                TextButton(enabled = currentUid != user.uid && !saving, onClick = { expanded = true }) {
                    Text(if (saving) "Guardando…" else if (user.role == "ADMINISTRADOR") "Administrador" else "Comerciante", fontSize = DesignTokens.bodyText, maxLines = 1)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("COMERCIANTE" to "Comerciante", "ADMINISTRADOR" to "Administrador").forEach { (role, label) ->
                        DropdownMenuItem(text = { Text(label) }, onClick = { expanded = false; onRoleChange(role) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPlatformScreen() {
    val repository = remember { AdminRepository() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var release by remember { mutableStateOf<PlatformRelease?>(null) }
    var selectedApk by remember { mutableStateOf<Uri?>(null) }
    val version = BuildConfig.VERSION_NAME
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val apkPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { selectedApk = it }
    fun refresh() {
        scope.launch {
            loading = true; error = ""
            runCatching { repository.loadPlatformRelease() }
                .onSuccess { release = it }
                .onFailure { error = it.localizedMessage ?: "No se pudo cargar la versión publicada." }
            loading = false
        }
    }
    LaunchedEffect(Unit) { refresh() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA)).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        item {
            Column(Modifier.padding(top = 16.dp, bottom = 2.dp)) {
                Text("PLATAFORMA", color = Color(0xFF3473CC), fontSize = DesignTokens.bodyText, letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp)); Text("App Android", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
                Text("Actualiza el APK ofrecido para descarga.", color = Muted, fontSize = DesignTokens.bodyText)
            }
        }
        if (error.isNotBlank()) item { AdminInlineError(error) }
        if (message.isNotBlank()) item { Text(message, color = Green, fontSize = DesignTokens.bodyText) }
        item {
            AppCard {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Text("Versión publicada", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
                    if (loading) CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    else if (release == null || release?.url.isNullOrBlank()) Text("No hay una versión publicada.", color = Muted, fontSize = DesignTokens.bodyText)
                    else {
                        Text("${release?.version.orEmpty()} · ${release?.notes.orEmpty()}", color = Muted, fontSize = DesignTokens.bodyText)
                        Text("El archivo ya está disponible en Storage.", color = Green, fontSize = DesignTokens.bodyText)
                    }
                }
            }
        }
        item {
            AppCard {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Text("Publicar app Android", color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
                    Text("La versión se comparte con la web y se toma de esta compilación.", color = Muted, fontSize = DesignTokens.bodyText)
                    VeriFixedTextField(version, {}, label = "Versión Android", modifier = Modifier.fillMaxWidth(), enabled = false)
                    Text(VersionHelper.getGreekVersionString(), color = Muted, fontSize = DesignTokens.bodyText)
                    OutlinedButton(onClick = { apkPicker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream")) }, modifier = Modifier.fillMaxWidth()) {
                        Text(selectedApk?.lastPathSegment?.substringAfterLast(':') ?: "Seleccionar archivo APK", maxLines = 1)
                    }
                    Button(enabled = !saving && selectedApk != null, onClick = {
                        val uri = selectedApk ?: return@Button
                        scope.launch {
                            saving = true; error = ""; message = ""
                            runCatching { repository.publishApk(context, uri, version) }
                                .onSuccess { release = it; selectedApk = null; message = "La versión quedó publicada." }
                                .onFailure { error = it.localizedMessage ?: "No se pudo publicar el APK." }
                            saving = false
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (saving) "Publicando…" else "Publicar versión")
                    }
                    Text("El APK estará disponible públicamente desde Storage.", color = Muted, fontSize = DesignTokens.bodyText)
                }
            }
        }
    }
}

@Composable
private fun AdminOrderRow(order: AdminOrderItem, onRemove: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(13.dp)) {
        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(order.customerName.ifBlank { "Pedido ${order.orderCode}" }, color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text("${order.orderCode} · ${order.paymentStatus.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }}", color = Muted, fontSize = DesignTokens.bodyText, maxLines = 1)
            }
            Text(formatCop(order.totalAmount), color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold)
            IconButton(onClick = onRemove) { Icon(Icons.Default.Delete, contentDescription = "Eliminar pedido", tint = Color(0xFFB54743)) }
        }
    }
}

@Composable
private fun AdminInlineError(message: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0F0)), shape = RoundedCornerShape(12.dp)) {
        Text(message, Modifier.fillMaxWidth().padding(12.dp), color = Color(0xFFB54747), fontSize = DesignTokens.bodyText)
    }
}

@Composable
private fun MiniMetric(label: String, value: String, tone: Color, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(13.dp)) {
        Column(Modifier.padding(horizontal = 13.dp, vertical = 12.dp)) { Text(label, color = Muted, fontSize = DesignTokens.bodyText); Spacer(Modifier.height(5.dp)); Text(value, color = tone, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun CompactOrder(order: OrderEntity) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(if (order.paymentStatus.startsWith("VERIFIED")) Color(0xFFE8F7F0) else Color(0xFFFFF4E3)), contentAlignment = Alignment.Center) {
            Icon(if (order.paymentStatus.startsWith("VERIFIED")) Icons.Default.CheckCircle else Icons.Default.QrCode2, null, tint = if (order.paymentStatus.startsWith("VERIFIED")) Green else Color(0xFFAA7A31), modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(9.dp)); Column(Modifier.weight(1f)) { Text(order.customerName.ifBlank { "Cliente" }, color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.SemiBold); Text(order.orderCode, color = Muted, fontSize = DesignTokens.bodyText) }
        Column(horizontalAlignment = Alignment.End) { Text(formatCop(order.totalAmount), color = Navy, fontSize = DesignTokens.bodyText, fontWeight = FontWeight.Bold); Text(if (order.paymentStatus.startsWith("VERIFIED")) "Verificado" else "Pendiente", color = if (order.paymentStatus.startsWith("VERIFIED")) Green else Color(0xFFAA7A31), fontSize = DesignTokens.bodyText) }
    }
    Divider(color = Color(0xFFF0F2F5))
}

@Composable
private fun OrderCard(order: OrderEntity, onItemDelivered: ((Int) -> Unit)?, onOrderDelivered: (() -> Unit)?, onRemoveOrder: (() -> Unit)? = null) {
    val items = runCatching {
        val json = org.json.JSONArray(order.itemsJson)
        (0 until json.length()).mapNotNull { index -> json.optJSONObject(index)?.let { it.optString("name", "Producto") to it.optInt("qty", 1) } }
    }.getOrDefault(emptyList())
    val deliveredIndexes = runCatching {
        val json = org.json.JSONArray(order.deliveredItemIndexesJson)
        (0 until json.length()).mapNotNull { index -> json.optInt(index, -1).takeIf { it >= 0 } }.toSet()
    }.getOrDefault(emptySet())
    val allItemsDelivered = items.isNotEmpty() && items.indices.all { it in deliveredIndexes }
    AppCard {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(order.orderCode, color = Navy, fontWeight = FontWeight.Bold, fontSize = DesignTokens.bodyText); Text(order.customerName.ifBlank { "Cliente" }, color = Muted, fontSize = DesignTokens.bodyText) }; Text(formatCop(order.totalAmount), color = Navy, fontWeight = FontWeight.Bold, fontSize = DesignTokens.bodyText) }
            Spacer(Modifier.height(8.dp)); Text(if (order.paymentStatus.startsWith("VERIFIED")) "Pago verificado" else "Pago pendiente", color = if (order.paymentStatus.startsWith("VERIFIED")) Green else Color(0xFFAA7A31), fontSize = DesignTokens.bodyText, fontWeight = FontWeight.SemiBold)
            items.forEachIndexed { index, (name, quantity) ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(
                        checked = index in deliveredIndexes,
                        onCheckedChange = { checked -> if (checked) onItemDelivered?.invoke(index) },
                        enabled = onItemDelivered != null && order.paymentStatus.startsWith("VERIFIED") && index !in deliveredIndexes,
                    )
                    Text("$name × $quantity", color = Navy, fontSize = DesignTokens.bodyText, modifier = Modifier.weight(1f))
                    Text(if (index in deliveredIndexes) "Entregado" else "Pendiente", color = if (index in deliveredIndexes) Green else Muted, fontSize = DesignTokens.bodyText)
                }
            }
            if (items.isEmpty()) {
                Spacer(Modifier.height(5.dp))
                Text("Este pedido no tiene productos detallados para confirmar la entrega.", color = Muted, fontSize = DesignTokens.bodyText)
            } else {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(
                        checked = order.deliveryStatus == "DELIVERED",
                        onCheckedChange = { checked -> if (checked) onOrderDelivered?.invoke() },
                        enabled = onOrderDelivered != null && order.paymentStatus.startsWith("VERIFIED") && allItemsDelivered && order.deliveryStatus != "DELIVERED",
                    )
                    Text(
                        if (order.deliveryStatus == "DELIVERED") "Pedido entregado" else "Marcar pedido completo como entregado",
                        color = if (order.deliveryStatus == "DELIVERED") Green else Navy,
                        fontSize = DesignTokens.bodyText,
                        modifier = Modifier.weight(1f),
                    )
                    Text("${deliveredIndexes.intersect(items.indices.toSet()).size}/${items.size}", color = Muted, fontSize = DesignTokens.bodyText)
                }
            }
            if (onRemoveOrder != null) {
                Spacer(Modifier.height(5.dp))
                TextButton(onClick = onRemoveOrder, modifier = Modifier.align(Alignment.End)) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFB54743))
                    Spacer(Modifier.width(5.dp))
                    Text("Eliminar pedido", color = Color(0xFFB54743), fontSize = DesignTokens.bodyText)
                }
            }
        }
    }
}

@Composable
private fun EmptyCard(text: String) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Text(text, color = Muted, fontSize = DesignTokens.bodyText, lineHeight = 20.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(22.dp))
    }
}

private fun formatCop(value: Long): String = "\$ ${NumberFormat.getIntegerInstance(Locale("es", "CO")).format(value)}"

private fun startPaymentListener(context: android.content.Context) {
    val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
    if (hasPaymentListenerAccess(enabled, context.packageName)) {
        androidx.core.content.ContextCompat.startForegroundService(context, Intent(context, PaymentMonitorService::class.java))
    }
}

private fun isPaymentListenerAccessGranted(context: android.content.Context): Boolean {
    val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
    return hasPaymentListenerAccess(enabled, context.packageName)
}

private fun openPaymentListenerSettings(context: android.content.Context): Boolean = runCatching {
    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
}.isSuccess

private fun requestPaymentListenerAccess(context: android.content.Context) {
    if (isPaymentListenerAccessGranted(context)) {
        startPaymentListener(context)
        return
    }
    openPaymentListenerSettings(context)
}

