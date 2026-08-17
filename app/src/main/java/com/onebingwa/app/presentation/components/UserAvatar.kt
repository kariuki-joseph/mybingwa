package com.onebingwa.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun UserAvatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    online: Boolean? = null,
    onClick: (() -> Unit)? = null,
    contentDescription: String? = null,
) {
    val avatarBg = MaterialTheme.colorScheme.primaryContainer
    val onlineColor = MaterialTheme.colorScheme.primary
    val offlineColor = MaterialTheme.colorScheme.error

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
                .background(avatarBg)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            role = Role.Button,
                            onClickLabel = contentDescription ?: "Profile",
                            onClick = onClick,
                        )
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                style = (if (size >= 72.dp) {
                    MaterialTheme.typography.headlineSmall
                } else {
                    MaterialTheme.typography.titleMedium
                }).copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.6.sp,
                ),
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
