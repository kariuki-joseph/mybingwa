package com.example.bingwahybrid.domain.utils

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.bingwahybrid.data.enums.TransactionStatus

@Composable
fun getColorForTransactionStatus(transactionStatus: TransactionStatus): Color {
    return when (transactionStatus) {
        TransactionStatus.SCHEDULED -> MaterialTheme.colorScheme.primary
        TransactionStatus.PROCESSING -> Color.Yellow
        TransactionStatus.SUCCESS -> Color.Green
        TransactionStatus.FAILED -> MaterialTheme.colorScheme.error
        TransactionStatus.UNMATCHED -> MaterialTheme.colorScheme.secondary
    }
}