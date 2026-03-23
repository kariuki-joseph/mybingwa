package com.example.bingwahybrid.presentation.autorenewal.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.transactions.components.TransactionList
import com.example.bingwahybrid.presentation.autorenewal.viewmodel.AutoRenewViewModel
import com.example.bingwahybrid.presentation.transactions.dto.TransactionSource
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoRenewScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: AutoRenewViewModel = hiltViewModel(),
) {
    val loadingState by viewModel.loadingState.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        TopAppBar(
            title = {
                Text("Auto Renewals")
            },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            })

        Spacer(modifier = Modifier.height(8.dp))
        AutoRenewScreenContent(
            loadingState = loadingState,
            transactions = transactions,
            onTransactionClick = {
                navController.navigate(
                    Route.TransactionDetails.name.replace(
                        "{transactionId}",
                        it.id.toString()
                    )
                        .replace(
                            "{hasScheduledTransactions}",
                            true.toString()
                        )
                )
            },
            onAddAutoRenew = {
                navController.navigate(Route.AddAutoRenew.name)
            }
        )
    }
}


@Composable
private fun AutoRenewScreenContent(
    loadingState: LoadingState = LoadingState.Idle,
    transactions: List<Transaction>,
    onTransactionClick: (Transaction) -> Unit,
    onAddAutoRenew: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        if (loadingState == LoadingState.Loading) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )

            return
        }

        if (transactions.isEmpty()) {
            Text(
                text = "Looks like you don’t have any auto-renewals yet. Tap the + button to set one up",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
            )
        } else {
            TransactionList(
                source = TransactionSource.ListSource(transactions),
                autoScroll = false,
                onTransactionClick = { onTransactionClick(it) },
                onRetry = { }
            )
        }

        FloatingActionButton(
            onClick = onAddAutoRenew,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 32.dp, end = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add AutoRenew Offer"
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun AutoRenewScreenPreview() {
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
        ),
    )

    AutoRenewScreenContent(
        loadingState = LoadingState.Loading,
        transactions = mockTransactions,
        onTransactionClick = {},
        onAddAutoRenew = {}
    )
}