package com.example.bingwahybrid.presentation.transactions.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.itemKey
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.presentation.transactions.dto.TransactionSource
import kotlinx.coroutines.delay
import java.util.UUID

@Composable
fun TransactionList(
    source: TransactionSource,
    autoScroll: Boolean = true,
    selectionMode: Boolean = false,
    selectedTransactions: Set<Transaction> = emptySet(),
    onTransactionClick: (Transaction) -> Unit = {},
    onRetry: (Transaction) -> Unit = {},
    onLongPress: (Transaction) -> Unit = {},
    onSelectToggle: (Transaction) -> Unit = {},
) {
    val listState = rememberLazyListState()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            now = System.currentTimeMillis()
        }
    }

    LaunchedEffect(source) {
        when (source) {
            is TransactionSource.ListSource -> {
                if (autoScroll && source.items.isNotEmpty()) {
                    listState.animateScrollToItem(0)
                }
            }

            is TransactionSource.PagingSource -> {
                if (autoScroll && source.items.itemCount > 0) {
                    listState.animateScrollToItem(0)
                }
            }
        }
    }

    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(0.dp),
        modifier = Modifier.fillMaxSize()
    ) {

        when (source) {
            is TransactionSource.ListSource -> {
                items(source.items, key = { it.id.toString() }) { transaction ->
                    Column {
                        TransactionItem(
                            transaction = transaction,
                            now = now,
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
            }

            is TransactionSource.PagingSource -> {
                val paged = source.items
                items(
                    count = paged.itemCount,
                    key = { index -> paged[index]?.id.toString() }
                ) { index ->
                    paged[index]?.let { transaction ->
                        Column {
                            TransactionItem(
                                transaction = transaction,
                                now = now,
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
                }

                if (paged.loadState.append is androidx.paging.LoadState.Loading) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(16.dp)
                        )
                    }
                }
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
                stableId = UUID.randomUUID(),
                name = "John Doe",
                phone = "0712345678",
                accountBalance = 1000
            ),
            offer = Offer(
                id = UUID.randomUUID(),
                name = "Discount 20%",
                ussdCode = "*123#",
                price = 100,
                type = OfferType.DATA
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
                stableId = UUID.randomUUID(),
                name = "Jane Doe",
                phone = "0712345679",
                accountBalance = 1500
            ),
            offer = Offer(
                id = UUID.randomUUID(),
                name = "Cashback Offer",
                ussdCode = "*456#",
                price = 200,
                type = OfferType.DATA
            )
        )
    )

    TransactionList(
        source = TransactionSource.ListSource(mockTransactions),
        onTransactionClick = { /* Handle click */ },
        onRetry = { /* Handle retry */ },
        onLongPress = { /* Handle long press */ },
        onSelectToggle = { /* Handle selection toggle */ }
    )
}