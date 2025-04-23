package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.enums.OfferType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.Transaction
import java.util.UUID

@Composable
fun TransactionList(
    autoScroll: Boolean = true,
    selectionMode: Boolean = false,
    transactions: List<Transaction>,
    selectedTransactions: Set<Transaction> = emptySet(),
    onTransactionClick: (Transaction) -> Unit = {},
    onRetry: (Transaction) -> Unit = {},
    onLongPress: (Transaction) -> Unit = {},
    onSelectToggle: (Transaction) -> Unit = {},
) {
    val listState = rememberLazyListState()

    LaunchedEffect(transactions.firstOrNull()?.id) {
        if (autoScroll && transactions.isNotEmpty()) {
            listState.scrollToItem(0)
        }
    }

    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(0.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(transactions, key = { it.id.toString() }) { transaction ->
            Column {
                TransactionItem(
                    transaction = transaction,
                    selectionMode = selectionMode,
                    selected = selectedTransactions.contains(transaction),
                    onClick = { onTransactionClick(transaction) },
                    onRetry = { onRetry(transaction) },
                    onLongPress = { onLongPress(transaction) },
                    onSelectToggle = { onSelectToggle(transaction) }
                )
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    thickness = 1.dp
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(84.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TransactionListPreview() {
    val mockTransactions = listOf(
        Transaction(
            id = UUID.randomUUID(),
            mpesaCode = "TA8SH5SJ84",
            amount = 500,
            mpesaMessage = "Payment received for Order #123",
            responseMessage = "Transaction successful",
            status = TransactionStatus.FAILED,
            time = System.currentTimeMillis(),
            customer = Customer(
                id = 1,
                name = "John Doe",
                phone = "0712345678",
                accountBalance = 1000
            ),
            offer = Offer(
                id = UUID.randomUUID(),
                name = "Discount 20%",
                ussdCode = "*123#",
                price = 100,
                type = OfferType.DATA,
                isSiteLinked = false
            ),
        ),
        Transaction(
            id = UUID.randomUUID(),
            mpesaCode = "TA8SH5SJ85",
            amount = 1000,
            mpesaMessage = "Payment received for Order #124",
            responseMessage = "Transaction successful",
            status = TransactionStatus.SUCCESS,
            time = System.currentTimeMillis(),
            customer = Customer(
                id = 2,
                name = "Jane Doe",
                phone = "0712345679",
                accountBalance = 1500
            ),
            offer = Offer(
                id = UUID.randomUUID(),
                name = "Cashback Offer",
                ussdCode = "*456#",
                price = 200,
                type = OfferType.DATA,
                isSiteLinked = true
            )
        )
    )

    TransactionList(
        transactions = mockTransactions,
        onTransactionClick = { /* Handle click */ },
        onRetry = { /* Handle retry */ },
        onLongPress = { /* Handle long press */ },
        onSelectToggle = { /* Handle selection toggle */ }
    )
}