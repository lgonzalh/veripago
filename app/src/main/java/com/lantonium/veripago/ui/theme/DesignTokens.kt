package com.lantonium.veripago.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/** Shared geometry and type scale for VeriPago's Android screens. */
object DesignTokens {
    val CardCornerRadius = VeriDimens.CardRadius
    val ControlCornerRadius = VeriDimens.ControlRadius
    val StandardControlHeight = VeriDimens.ControlHeight
    val FieldContainerHeight = VeriDimens.FieldHeight
    val StandardBorderWidth = VeriDimens.BorderWidth
    val bodyText = VeriType.Operational
    val fieldLabel = VeriType.Supporting
    val DenseSectionSpacing = VeriDimens.SectionSpacing
    val CompactCardPadding = VeriDimens.CompactCardPadding
    val DenseCardPadding = VeriDimens.CardPadding
    val SummaryValue = VeriType.Supporting
    val CompactControlHeight = VeriDimens.ControlHeight
    val CompactFieldContainerHeight = VeriDimens.FieldHeight
    val CompactBodyText = VeriType.Operational
    val CompactFieldLabel = VeriType.Label

    @Composable
    fun standardBorder(): BorderStroke = BorderStroke(StandardBorderWidth, MaterialTheme.colorScheme.outlineVariant)
}
