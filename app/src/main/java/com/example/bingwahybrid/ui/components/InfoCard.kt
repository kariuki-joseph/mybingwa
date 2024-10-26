package com.example.bingwahybrid.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.models.TransactionDTO
import com.example.bingwahybrid.utils.formatDateTime
import com.example.bingwahybrid.utils.getColorForTransactionStatus

@Composable
fun InfoCard(
    modifier: Modifier = Modifier,
    onCopy: (phone: String) -> Unit = {},
    transactionDTO: TransactionDTO,
    onRetry: (transaction: TransactionDTO) -> Unit = {},
    onReschedule: (transaction: TransactionDTO) -> Unit = {},
) {
    Card(
        modifier = modifier
            .padding(16.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = transactionDTO.customer.phone,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clickable {
                                onCopy(transactionDTO.customer.phone)
                            }
                    )
                }
                Text(
                    text = formatDateTime(transactionDTO.transaction.time),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    transactionDTO.offer?.let { offer ->
                        Text(text = "${offer.name} ", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "(${offer.ussdCode})",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Text(
                    text = "Ksh ${transactionDTO.transaction.amount}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight(700)
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Response", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                transactionDTO.transaction.responseMessage,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = getColorForTransactionStatus(transactionDTO.transaction.status)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Mpesa Message", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = transactionDTO.transaction.mpesaMessage,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))

            when (transactionDTO.transaction.status) {
                TransactionStatus.FAILED -> {
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onRetry(transactionDTO) }
                    ) {
                        Text(
                            text = "Retry",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                TransactionStatus.UNMATCHED -> {
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onReschedule(transactionDTO) }
                    ) {
                        Text(
                            text = "Reschedule",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                else -> {}
            }
        }
    }
}