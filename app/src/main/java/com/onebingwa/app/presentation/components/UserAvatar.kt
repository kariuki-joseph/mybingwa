package com.onebingwa.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun UserAvatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    online: Boolean? = null,
    onClick: (() -> Unit)? = null,
) {
    val avatarBg = Color(0xFFE8F6EE)
    val onlineColor = Color(0xFF00A651)
    val offlineColor = Color(0xFFC62828)

    Box(modifier = modifier.size(size)) {
        val avatarModifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(avatarBg)
        Box(
            modifier = if (onClick != null) {
                avatarModifier.clickable(onClick = onClick)
            } else {
                avatarModifier
            },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                style = if (size >= 72.dp) {
                    MaterialTheme.typography.headlineSmall
                } else {
                    MaterialTheme.typography.titleMedium
                },
                color = MaterialTheme.colorScheme.primary,
            )
        }

        if (online != null) {
            val dotSize = (size * 0.22f).coerceIn(8.dp, 14.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(if (online) onlineColor else offlineColor),
            )
        }
    }
}

fun agentDisplayName(firstName: String?, lastName: String?): String {
    return listOfNotNull(firstName, lastName)
        .joinToString(" ")
        .ifBlank { "Agent" }
}

fun agentInitials(displayName: String): String {
    return displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "OB" }
}
