package com.example.bingwahybrid.domain.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.bingwahybrid.data.enums.TransactionStatus

fun getIconForTransactionStatus(status: TransactionStatus): ImageVector {
    return when (status) {
        TransactionStatus.SCHEDULED -> Icons.Filled.Schedule
        TransactionStatus.PROCESSING -> Icons.Filled.HourglassEmpty
        TransactionStatus.SUCCESS -> Icons.Filled.Check
        TransactionStatus.FAILED -> Icons.Filled.Refresh
        TransactionStatus.UNMATCHED -> Icons.Filled.Info
    }
}