package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.presentation.dto.TransactionDTO
import com.example.bingwahybrid.domain.utils.formatTimeAgo
import com.example.bingwahybrid.domain.utils.getColorForTransactionStatus

@Composable
fun TransactionItem(
    transaction: TransactionDTO,
    modifier: Modifier = Modifier,
    onClick: (TransactionDTO) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable { onClick(transaction) }
    ) {
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.inversePrimary, CircleShape)
            ) {
                val icon = when (transaction.transaction.status) {
                    TransactionStatus.SCHEDULED -> Icons.Filled.Refresh
                    TransactionStatus.PROCESSING -> Icons.Filled.HourglassEmpty
                    TransactionStatus.SUCCESS -> Icons.Filled.Check
                    TransactionStatus.FAILED -> Icons.Filled.Refresh
                    TransactionStatus.UNMATCHED -> Icons.Filled.Info

                }
                val iconColor = getColorForTransactionStatus(transaction.transaction.status)

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.Center),
                    tint = iconColor
                )
            }
        }
        Column(
            modifier = Modifier.weight(3f)
        ) {
            Text(
                text = transaction.customer.name, style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            transaction.offer?.let {
                Text(
                    text = it.name,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Dot(transaction.transaction.status)
        }
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.weight(3f)
        ) {
            Text(
                text = formatTimeAgo(transaction.transaction.time),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
            )
            Text(
                text = "Ksh. ${transaction.transaction.amount}",
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}