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
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.utils.formatTimeAgo
import com.example.bingwahybrid.domain.utils.getColorForTransactionStatus
import java.util.UUID

@Composable
fun TransactionItem(
    transaction: Transaction,
    modifier: Modifier = Modifier,
    onClick: (Transaction) -> Unit,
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
            ) {
                val icon = when (transaction.status) {
                    TransactionStatus.SCHEDULED -> Icons.Filled.Schedule
                    TransactionStatus.PROCESSING -> Icons.Filled.HourglassEmpty
                    TransactionStatus.SUCCESS -> Icons.Filled.Check
                    TransactionStatus.FAILED -> Icons.Filled.Refresh
                    TransactionStatus.UNMATCHED -> Icons.Filled.Info

                }
                val iconColor = getColorForTransactionStatus(transaction.status)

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
            Dot(transaction.status)
        }
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.weight(3f)
        ) {
            Text(
                text = formatTimeAgo(transaction.time),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
            )
            Text(
                text = "Ksh. ${transaction.amount}",
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TransactionItemPreview() {
    val transaction = Transaction(
        id = UUID.randomUUID(),
        amount = 20,
        customer = Customer(
            id = 1,
            name = "John Doe",
            phone = "012345678",
            accountBalance = 200
        ),
        time = System.currentTimeMillis(),
        mpesaMessage = "Confirmed You have received",
        responseMessage = "Request Submitted Successfully",
        status = TransactionStatus.SCHEDULED,
        offer = null
    )

    TransactionItem(
        transaction = transaction,
        onClick = {}
    )
}