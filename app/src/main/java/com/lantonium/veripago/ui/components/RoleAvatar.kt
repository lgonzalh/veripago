package com.lantonium.veripago.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

private val AdminBadgeColor = Color(0xFF2C69DC)
private val MerchantBadgeColor = Color(0xFF1FB879)
private val UnknownBadgeColor = Color(0xFF667085)

internal fun roleBadgeColor(role: String): Color = when (role.uppercase()) {
    "ADMINISTRADOR" -> AdminBadgeColor
    "COMERCIANTE" -> MerchantBadgeColor
    else -> UnknownBadgeColor
}

@Composable
fun RoleAvatar(
    photoUrl: String,
    displayName: String,
    role: String,
    size: Dp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val roleLabel = when (role.uppercase()) {
        "ADMINISTRADOR" -> "Administrador"
        "COMERCIANTE" -> "Comerciante"
        else -> "Sin rol"
    }
    val accent = roleBadgeColor(role)
    val badgeSize = (size * 0.34f).coerceAtLeast(10.dp)
    val rootModifier = modifier
        .size(size)
        .semantics { contentDescription = "Perfil $roleLabel de $displayName" }
        .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))

    Box(rootModifier, contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .fillMaxSize()
                .border(3.dp, accent, CircleShape)
                .padding(3.dp)
                .clip(CircleShape)
                .background(Color(0xFFEAF2FF)),
            contentAlignment = Alignment.Center,
        ) {
            if (photoUrl.isNotBlank()) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Text(displayName.firstOrNull()?.uppercase() ?: "G", color = accent, fontWeight = FontWeight.Bold)
            }
        }
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .size(badgeSize)
                .background(accent, CircleShape)
                .border(2.dp, Color.White, CircleShape),
        )
    }
}
