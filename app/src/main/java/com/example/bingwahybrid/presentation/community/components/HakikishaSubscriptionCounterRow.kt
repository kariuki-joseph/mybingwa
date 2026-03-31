package com.example.bingwahybrid.presentation.community.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun HakikishaSubscriptionCounterRow(
    remainingMs: Long,
    onCounterClick: () -> Unit,
) {
    val remainingTime = remember(remainingMs) {
        if (remainingMs > 0) {
            val totalHours = remainingMs / (1000 * 60 * 60)
            val minutes = (remainingMs / (1000 * 60)) % 60

            if (totalHours >= 24) {
                val days = totalHours / 24
                val hours = totalHours % 24
                String.format(Locale.getDefault(), "%dd %02dh", days, hours)
            } else {
                String.format(Locale.getDefault(), "%02dh %02dmin", totalHours, minutes)
            }
        } else {
            "Expired"
        }
    }

    val isExpired = remainingMs <= 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.End,
    ) {
        Row(
            modifier = Modifier.clickable { onCounterClick() },
            horizontalArrangement = Arrangement.Start,
        ) {
            Text(
                modifier = Modifier.alignByBaseline(),
                text = remainingTime,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isExpired) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    textDecoration = TextDecoration.Underline,
                ),
            )
            if (!isExpired) {
                Text(
                    modifier = Modifier.alignByBaseline(),
                    text = " remaining",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Normal,
                        color = Color.Gray
                    ),
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Active — hours & minutes")
@Composable
private fun HakikishaSubscriptionCounterRowPreviewActiveHours() {
    MaterialTheme {
        HakikishaSubscriptionCounterRow(
            remainingMs = ((23L * 60 + 57) * 60 * 1000),
            onCounterClick = {},
        )
    }
}

@Preview(showBackground = true, name = "Active — days")
@Composable
private fun HakikishaSubscriptionCounterRowPreviewActiveDays() {
    MaterialTheme {
        HakikishaSubscriptionCounterRow(
            remainingMs = (2L * 24 * 60 * 60 * 1000) + (5L * 60 * 60 * 1000),
            onCounterClick = {},
        )
    }
}

@Preview(showBackground = true, name = "Expired")
@Composable
private fun HakikishaSubscriptionCounterRowPreviewExpired() {
    MaterialTheme {
        HakikishaSubscriptionCounterRow(
            remainingMs = 0L,
            onCounterClick = {},
        )
    }
}