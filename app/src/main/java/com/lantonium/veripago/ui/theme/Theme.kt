package com.lantonium.veripago.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.lantonium.veripago.R

private val VeriPagoFontFamily = FontFamily(Font(R.font.ford_antenna_regular, FontWeight.Normal))
private val BaseTypography = Typography()
private val VeriPagoTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.ScreenTitle),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.ScreenTitle),
    displaySmall = BaseTypography.displaySmall.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.ScreenTitle),
    headlineLarge = BaseTypography.headlineLarge.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.ScreenTitle, fontWeight = FontWeight.SemiBold),
    headlineMedium = BaseTypography.headlineMedium.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.ScreenTitle, fontWeight = FontWeight.SemiBold),
    headlineSmall = BaseTypography.headlineSmall.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.ScreenTitle, fontWeight = FontWeight.SemiBold),
    titleLarge = BaseTypography.titleLarge.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.ScreenTitle, fontWeight = FontWeight.SemiBold),
    titleMedium = BaseTypography.titleMedium.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.Operational),
    titleSmall = BaseTypography.titleSmall.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.Operational),
    bodyLarge = BaseTypography.bodyLarge.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.Operational),
    bodyMedium = BaseTypography.bodyMedium.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.Operational),
    bodySmall = BaseTypography.bodySmall.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.Supporting),
    labelLarge = BaseTypography.labelLarge.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.Operational),
    labelMedium = BaseTypography.labelMedium.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.Label),
    labelSmall = BaseTypography.labelSmall.copy(fontFamily = VeriPagoFontFamily, fontSize = VeriType.Label),
)

@Composable
fun VeriPagoTheme(content: @Composable () -> Unit) {
    val currentDensity = LocalDensity.current
    val compactDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale.coerceAtMost(1.05f),
    )
    CompositionLocalProvider(LocalDensity provides compactDensity) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = Color(0xFF2168D4),
                secondary = Color(0xFF12A875),
                background = Color(0xFFF5F7FA),
                surface = Color.White,
                onPrimary = Color.White,
                onBackground = Color(0xFF172A43),
            ),
            shapes = VeriPagoShapes.material,
            typography = VeriPagoTypography,
            content = content,
        )
    }
}
