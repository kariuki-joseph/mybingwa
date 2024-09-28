package com.example.bingwahybrid.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.models.Transaction

@Composable
fun TransactionItem(transaction: Transaction) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
    ) {
        Column(
            modifier = Modifier.weight(2f)
        ) {
             Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.inversePrimary, CircleShape)
            ){
                 val icon = when (transaction.status) {
                     TransactionStatus.SUCCESS -> Icons.Filled.Check
                     TransactionStatus.PENDING -> Icons.Filled.HourglassEmpty
                     TransactionStatus.FAILED -> Icons.Filled.Refresh
                 }
                 val iconColor = when (transaction.status) {
                    TransactionStatus.SUCCESS -> Color.Green
                    TransactionStatus.PENDING -> Color.Yellow
                    TransactionStatus.FAILED -> MaterialTheme.colorScheme.error
                 }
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
            Text(text = transaction.customerName, style = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            ))
            Text(text = transaction.offerName, style = MaterialTheme.typography.titleSmall)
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
            Text(text = transaction.time, style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                )
            Text(text = "Ksh. ${transaction.amount}", style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TransactionItemPreview() {
    TransactionItem(
        Transaction(
            id = 1,
            customerName = "John Doe",
            offerName = "1 GB for 24 hours",
            time = "12:00 PM",
            amount = 99,
            status = TransactionStatus.FAILED
        )
    )
}
