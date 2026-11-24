package com.lantonium.veripago.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lantonium.veripago.ui.theme.DesignTokens
import com.lantonium.veripago.ui.theme.VeriDimens
import com.lantonium.veripago.ui.theme.VeriType

@Composable
fun VeriSmartAccordion(
    title: String,
    summary: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
    valueFontSize: androidx.compose.ui.unit.TextUnit = VeriType.Operational,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(VeriDimens.ControlRadius)
    val arrowRotation by animateFloatAsState(if (expanded) 180f else 0f, label = "accordion-arrow")
    Column(modifier.fillMaxWidth().animateContentSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(VeriDimens.AccordionHeaderHeight)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surface)
                .border(DesignTokens.standardBorder(), shape)
                .clickable { onExpandedChange(!expanded) }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                "$title · $summary",
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = VeriType.Operational,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!value.isNullOrBlank()) {
                Text(value, color = MaterialTheme.colorScheme.onSurface, fontSize = valueFontSize, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(Modifier.graphicsLayer { rotationZ = arrowRotation }, contentAlignment = Alignment.Center) {
                Text("⌄", color = MaterialTheme.colorScheme.primary, fontSize = 18.sp, lineHeight = 18.sp, maxLines = 1)
            }
        }
        if (expanded) content()
    }
}

@Composable
fun VeriCompactAction(
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(VeriDimens.ControlRadius)
    Box(
        modifier.size(VeriDimens.StepperControlSize).clip(shape)
            .background(if (enabled) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
            .border(DesignTokens.standardBorder(), shape)
            .semantics { this.contentDescription = contentDescription }
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurface, fontSize = VeriType.Operational, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
