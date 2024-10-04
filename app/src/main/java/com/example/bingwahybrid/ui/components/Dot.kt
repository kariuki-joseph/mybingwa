package com.example.bingwahybrid.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.data.enums.TransactionStatus

@Composable
fun Dot(
    transactionStatus: TransactionStatus = TransactionStatus.PROCESSING
    ) {
    val color = when (transactionStatus) {
        TransactionStatus.SCHEDULED -> Color.Blue
        TransactionStatus.PROCESSING -> Color.Yellow
        TransactionStatus.SUCCESS -> Color.Green
        TransactionStatus.FAILED -> MaterialTheme.colorScheme.error
        TransactionStatus.UNMATCHED -> MaterialTheme.colorScheme.secondary
    }
    Box(
        modifier = Modifier
            .size(8.dp)
            .background(color, CircleShape)
    )
}

@Preview()
@Composable
fun DotPreview() {
    Dot()
}