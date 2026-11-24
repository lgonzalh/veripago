package com.lantonium.veripago.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/** Shared geometry and type scale for VeriPago's Android screens. */
object DesignTokens {
    val CardCornerRadius: Dp = 16.dp
    val ControlCornerRadius: Dp = 12.dp
    val StandardControlHeight: Dp = 52.dp
    val FieldContainerHeight: Dp = 60.dp
    val StandardBorderWidth: Dp = 1.dp
    val bodyText: TextUnit = 15.sp
    val fieldLabel: TextUnit = 12.sp
    val DenseSectionSpacing: Dp = 3.dp
    val CompactCardPadding: Dp = 6.dp
    val DenseCardPadding: Dp = 8.dp
    val SummaryValue: TextUnit = 13.sp
    val CompactControlHeight: Dp = 40.dp
    val CompactFieldContainerHeight: Dp = 48.dp
    val CompactBodyText: TextUnit = 13.sp
    val CompactFieldLabel: TextUnit = 11.sp

    @Composable
    fun standardBorder(): BorderStroke = BorderStroke(StandardBorderWidth, MaterialTheme.colorScheme.outlineVariant)
}
