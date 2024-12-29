package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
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
import com.example.bingwahybrid.data.enums.OfferType
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.Transaction
import java.util.UUID

@Composable
fun TransactionList(
    transactions: List<Transaction>,
    onTransactionClick: (Transaction) -> Unit = {},
    onRetry: (Transaction) -> Unit = {}
) {
    val listState = rememberLazyListState()

    // Optional: delay scrolling for a smoother experience
    LaunchedEffect(transactions.size) {
        if (transactions.isNotEmpty() && listState.firstVisibleItemIndex < 2) {
            listState.animateScrollToItem(transactions.size - 1)
        }
    }

    LazyColumn(
        state = listState,
        reverseLayout = true,
        verticalArrangement = Arrangement.spacedBy(0.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // layout is reversed, so this one will appear at the bottom
        item {
            Spacer(modifier = Modifier.height(84.dp))
        }
        
        items(transactions, key = { it.id.toString() }) { transaction ->
            AnimatedVisibility(
                visible = true,
                enter = slideInVertically(initialOffsetY = { height -> -height }) + fadeIn() + scaleIn(),
                exit = fadeOut()
            ) {
                Column {
                    TransactionItem(
                        transaction = transaction,
                        onClick = { onTransactionClick(transaction) },
                        onRetry = onRetry
                    )
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        thickness = 1.dp
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TransactionListPreview() {
    val mockTransactions = listOf(
        Transaction(
            id = UUID.randomUUID(),
            amount = 500,
            mpesaMessage = "Payment received for Order #123",
            responseMessage = "Transaction successful",
            status = TransactionStatus.FAILED,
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
            )
        ),
        Transaction(
            id = UUID.randomUUID(),
            amount = 1000,
            mpesaMessage = "Payment received for Order #124",
            responseMessage = "Transaction successful",
            status = TransactionStatus.SUCCESS,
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
        ),
        Transaction(
            id = UUID.randomUUID(),
            amount = 750,
            mpesaMessage = "Payment for electricity bill",
            responseMessage = "Transaction successful",
            status = TransactionStatus.SUCCESS,
            customer = Customer(
                id = 3,
                name = "Alex Smith",
                phone = "0723456789",
                accountBalance = 500
            ),
            offer = null
        ),
        Transaction(
            id = UUID.randomUUID(),
            amount = 200,
            mpesaMessage = "Airtime purchase",
            responseMessage = "Transaction successful",
            status = TransactionStatus.SUCCESS,
            customer = Customer(
                id = 4,
                name = "Mary Johnson",
                phone = "0734567890",
                accountBalance = 300
            ),
            offer = Offer(
                id = UUID.randomUUID(),
                name = "Top-up Bonus",
                ussdCode = "*789#",
                price = 50,
                type = OfferType.SMS,
                isSiteLinked = false
            )
        ),
        Transaction(
            id = UUID.randomUUID(),
            amount = 1500,
            mpesaMessage = "Payment for Order #125",
            responseMessage = "Transaction scheduled",
            status = TransactionStatus.SCHEDULED,
            customer = Customer(
                id = 5,
                name = "Chris Evans",
                phone = "0745678901",
                accountBalance = 2000
            ),
            offer = Offer(
                id = UUID.randomUUID(),
                name = "Free Shipping",
                ussdCode = "*101#",
                price = 0,
                type = OfferType.VOICE,
                isSiteLinked = true
            )
        )
    )

    TransactionList(transactions = mockTransactions)
}
