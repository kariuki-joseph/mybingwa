package com.example.bingwahybrid.domain.utils

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.bingwahybrid.domain.enums.TransactionStatus

@Composable
fun getColorForTransactionStatus(transactionStatus: TransactionStatus): Color {
    return when (transactionStatus) {
        TransactionStatus.SCHEDULED -> MaterialTheme.colorScheme.tertiary
        TransactionStatus.PROCESSING -> MaterialTheme.colorScheme.primary
        TransactionStatus.SUCCESS -> MaterialTheme.colorScheme.primary
        TransactionStatus.FAILED -> MaterialTheme.colorScheme.error
        TransactionStatus.FAILED_OFFER_DEACTIVATED -> MaterialTheme.colorScheme.error
        TransactionStatus.FAILED_ALREADY_RECOMMENDED -> MaterialTheme.colorScheme.error
        TransactionStatus.UNMATCHED -> MaterialTheme.colorScheme.secondary
        TransactionStatus.RESCHEDULED -> MaterialTheme.colorScheme.tertiary
        TransactionStatus.PAUSED -> MaterialTheme.colorScheme.tertiary
        TransactionStatus.BLOCKED -> MaterialTheme.colorScheme.error
        TransactionStatus.ENGAGE_BOT_ACTIVE -> MaterialTheme.colorScheme.tertiary
        TransactionStatus.PENDING_AWAITING_COMMISSION -> MaterialTheme.colorScheme.tertiary
    }
}