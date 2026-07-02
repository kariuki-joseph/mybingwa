package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowOverflow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bingwahybrid.domain.engine.FormatUssdUseCase
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.TransactionHistoryEntry
import com.example.bingwahybrid.domain.model.Transaction.Companion.isAutoRenewalParentTransaction
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.utils.formatDateTime
import com.example.bingwahybrid.domain.utils.getColorForTransactionStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InfoCard(
    modifier: Modifier = Modifier,
    transaction: Transaction,
    transactionHistory: List<TransactionHistoryEntry> = emptyList(),
    topUpTransactions: List<Transaction> = emptyList(),
    onRetry: (transaction: Transaction) -> Unit = {},
    isRetrying: Boolean,
    isMarkingAsSuccessful: Boolean = false,
    onMarkAsSuccessful: (transaction: Transaction) -> Unit = {},
    onReschedule: (transaction: Transaction) -> Unit = {},
    onDelete: (transaction: Transaction) -> Unit = {},
    onTapOffer: (offer: Offer) -> Unit = {},
    onTapCustomer: (customer: Customer) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    var isPhoneCopied by remember { mutableStateOf(false) }
    var isUssdCopied by remember { mutableStateOf(false) }

    val mpesaMessages = remember(transaction.id, topUpTransactions) {
        transaction.mpesaMessages(topUpTransactions)
    }

    val responseItems = remember(transactionHistory, transaction.responseMessage) {
        buildList {
            addAll(transactionHistory.map { it.response })
            if (transaction.responseMessage.isNotBlank()) {
                add(transaction.responseMessage)
            }
        }
    }

    var responseIndex by remember(transaction.id) {
        mutableIntStateOf(responseItems.lastIndex.coerceAtLeast(0))
    }
    var mpesaIndex by remember(transaction.id) {
        mutableIntStateOf(mpesaMessages.lastIndex.coerceAtLeast(0))
    }

    LaunchedEffect(responseItems.size) {
        responseIndex = responseItems.lastIndex.coerceAtLeast(0)
    }
    LaunchedEffect(mpesaMessages.size) {
        mpesaIndex = mpesaMessages.lastIndex.coerceAtLeast(0)
    }

    val selectedHistoryEntry = transactionHistory.getOrNull(responseIndex)
    val displayOffer = selectedHistoryEntry?.offer ?: transaction.offer

    fun copyToClipboard(value: String, setFlag: (Boolean) -> Unit) {
        clipboardManager.setText(AnnotatedString(value))
        setFlag(true)
        scope.launch {
            delay(2000)
            setFlag(false)
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp) // 👈 more height between rows
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = transaction.customer.phone,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = TextDecoration.Underline
                    ),
                    modifier = Modifier.clickable { onTapCustomer(transaction.customer) },
                )
                IconButton(
                    modifier = Modifier
                        .padding(start = 5.dp)
                        .size(24.dp),
                    onClick = {
                        copyToClipboard(transaction.customer.phone) { isPhoneCopied = it }
                    }
                ) {
                    Icon(
                        imageVector = if (isPhoneCopied) Icons.Filled.Check else Icons.Default.ContentCopy,
                        contentDescription = if (isPhoneCopied) "Copied" else "Copy",
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = formatDateTime(transaction.rescheduleInfo?.time ?: transaction.time),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    maxItemsInEachRow = Int.MAX_VALUE,
                    maxLines = Int.MAX_VALUE,
                    overflow = FlowRowOverflow.Clip
                ) {
                    displayOffer?.let { offer ->
                        Text(
                            text = offer.name,
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = TextDecoration.Underline
                            ),
                            modifier = Modifier.clickable { onTapOffer(offer) }
                        )

                        Text(
                            text = "(",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        )

                        Text(
                            text = offer.ussdCode,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        )

                        IconButton(
                            modifier = Modifier.size(20.dp),
                            onClick = {
                                val ussdCode = FormatUssdUseCase().invoke(
                                    offer.ussdCode,
                                    transaction.customer.phone,
                                    transaction.amount
                                )
                                copyToClipboard(ussdCode) { isUssdCopied = it }
                            }
                        ) {
                            Icon(
                                imageVector = if (isUssdCopied) Icons.Filled.Check else Icons.Default.ContentCopy,
                                contentDescription = if (isUssdCopied) "Copied" else "Copy",
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Text(
                            text = ")",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        )
                    }
                }

                // Amount stays aligned to the end of the row
                Text(
                    text = "Ksh. ${transaction.amount}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight(700)
                    )
                )
            }


            // Response (if not scheduled/unmatched/processing)
            when (transaction.status) {
                TransactionStatus.UNMATCHED, TransactionStatus.SCHEDULED, TransactionStatus.PROCESSING -> {
                    // Hide response
                }

                else -> {
                    if (!transaction.isAutoRenewalParentTransaction() && transactionHistory.isNotEmpty()) {
                        val responseColors = buildList {
                            addAll(transactionHistory.map { getColorForTransactionStatus(it.status) })
                            if (transaction.responseMessage.isNotBlank()) {
                                add(getColorForTransactionStatus(transaction.status))
                            }
                        }

                        PagedTextNavigator(
                            items = responseItems,
                            itemColors = responseColors,
                            selectedIndex = responseIndex,
                            onSelectedIndexChange = { responseIndex = it },
                            title = "Response",
                            textStyle = MaterialTheme.typography.bodySmall,
                        )
                    } else if (
                        !transaction.isAutoRenewalParentTransaction() &&
                        transaction.responseMessage.isNotBlank()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Response",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = transaction.responseMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = getColorForTransactionStatus(transaction.status),
                            )
                        }
                    }
                }
            }

            if (mpesaMessages.isNotEmpty()) {
                PagedTextNavigator(
                    items = mpesaMessages,
                    selectedIndex = mpesaIndex,
                    onSelectedIndexChange = { mpesaIndex = it },
                    title = "Mpesa Message",
                )
            }

            // Action buttons row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.Bottom
            ) {
                ActionButtons(
                    transaction = transaction,
                    isRetrying = isRetrying,
                    isMarkingAsSuccessful = isMarkingAsSuccessful,
                    onDelete = { onDelete(transaction) },
                    onReschedule = { onReschedule(transaction) },
                    onMarkAsSuccessful = { onMarkAsSuccessful(transaction) },
                    onRetry = { onRetry(transaction) },
                )
            }
        }
    }
}

@Composable
fun ActionButtons(
    transaction: Transaction,
    isRetrying: Boolean,
    isMarkingAsSuccessful: Boolean = false,
    onDelete: () -> Unit = {},
    onReschedule: () -> Unit = {},
    onMarkAsSuccessful: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    val canMarkAsSuccessful = transaction.status != TransactionStatus.SUCCESS &&
            transaction.status != TransactionStatus.PROCESSING &&
            !transaction.isAutoRenewalParentTransaction()
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
            Icon(imageVector = Icons.Outlined.Delete, contentDescription = "Delete")
        }
        IconButton(
            onClick = onReschedule,
            modifier = Modifier.size(24.dp),
            enabled = !transaction.isAutoRenewalParentTransaction()
        ) {
            Icon(imageVector = Icons.Default.Schedule, contentDescription = "Reschedule")
        }
        if (isMarkingAsSuccessful) {
            IconButton(onClick = {}, modifier = Modifier.size(24.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            }
        } else {
            IconButton(
                onClick = onMarkAsSuccessful,
                modifier = Modifier.size(24.dp),
                enabled = canMarkAsSuccessful,
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "Mark as successful",
                )
            }
        }
        if (isRetrying) {
            IconButton(onClick = {}, modifier = Modifier.size(24.dp)) {
                CircularProgressIndicator()
            }
        } else {
            IconButton(
                onClick = onRetry,
                modifier = Modifier.size(24.dp),
//                enabled = when {
//                    transaction.status == TransactionStatus.SUCCESS -> false
//                    transaction.status == TransactionStatus.PROCESSING -> false
//                    transaction.status == TransactionStatus.UNMATCHED -> false
//                    transaction.isAutoRenewalParentTransaction() -> false
//                    else -> true
//                }
            ) {
                Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Retry")
            }
        }
    }
}

@Preview(showBackground = false)
@Composable
private fun InfoCardPreview() {
    val offer = Offer(
        id = UUID.randomUUID(),
        name = "2GB for 2 Hours",
        ussdCode = "*188*2*1*BH*1#",
        price = 30,
        type = OfferType.DATA
    )
    val transaction = Transaction(
        id = UUID.randomUUID(),
        mpesaCode = "TBW98D1OKF",
        amount = 20,
        customer = Customer(
            id = 1,
            stableId = UUID.randomUUID(),
            name = "John Doe",
            phone = "012345678",
            accountBalance = 200
        ),
        time = System.currentTimeMillis(),
        mpesaMessage = "Confirmed You have received",
        responseMessage = "Request Submitted Successfully",
        status = TransactionStatus.UNMATCHED,
        offer = offer,
    )

    InfoCard(
        transaction = transaction,
        isRetrying = false,
        onRetry = {},
        onReschedule = {},
        onDelete = {}
    )
}
