package com.example.bingwahybrid.presentation.transactions.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.enums.DeleteState
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.enums.RescheduleMode
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.model.RescheduleInfo
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.TransactionHistoryEntry
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.domain.utils.formatDateTime
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.ui.components.InfoCard
import com.example.bingwahybrid.presentation.ui.components.ScheduledTransactionItem
import com.example.bingwahybrid.presentation.transactions.viewmodel.TransactionDetailsViewModel
import com.example.bingwahybrid.presentation.transactions.viewmodel.TransactionDetailsViewModel.Companion.TRANSACTION_NOT_FOUND_MESSAGE
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun TransactionDetailsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: TransactionDetailsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = { navController.popBackStack() },
    transactionId: UUID,
    hasScheduledTransactions: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val deleteState by viewModel.deleteState.collectAsState()
    val snackBarMessage by viewModel.snackbarMessage.collectAsState()
    val transaction by viewModel.transaction.collectAsState()
    val scheduledTransactions by viewModel.scheduledTransactions.collectAsState()
    val isRetrying by viewModel.isRetrying.collectAsState()
    val isMarkingAsSuccessful by viewModel.isMarkingAsSuccessful.collectAsState()
    val transactionLoadingState by viewModel.loadingState.collectAsState()
    val topUpTransactions by viewModel.topUpTransactions.collectAsState()
    val transactionHistory by viewModel.transactionHistory.collectAsState()
    val scheduledTransactionsLoadingState by viewModel.scheduledTransactionsLoadingState.collectAsState()

    LaunchedEffect(deleteState) {
        when (deleteState) {
            DeleteState.Deleted -> {
                showDeleteDialog = false
                navController.popBackStack()
                SnackbarManager.showMessage(scope, "Transaction deleted successfully")
            }

            else -> {}
        }
    }

    LaunchedEffect(snackBarMessage) {
        snackBarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    LaunchedEffect(transactionId) {
        viewModel.getTransaction(transactionId)
        if (hasScheduledTransactions) {
            viewModel.getScheduledTransactionsForTransactionId(transactionId)
        }
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Transaction Details") }, navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        })
    }) { paddingValues ->
        Box(
            modifier = modifier
                .padding(paddingValues)
                .fillMaxSize(),
        ) {
            when (transactionLoadingState) {
                is LoadingState.Loading -> {
                    TransactionDetailsStatusContent(
                        modifier = Modifier.align(Alignment.TopCenter),
                        showLoading = true,
                    )
                }

                is LoadingState.Failure -> {
                    TransactionDetailsStatusContent(
                        modifier = Modifier.align(Alignment.TopCenter),
                        message = (transactionLoadingState as LoadingState.Failure).error,
                        onGoBack = onBackClick,
                    )
                }

                is LoadingState.Success, LoadingState.Idle -> {
                    transaction?.let { loadedTransaction ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            TransactionDetailsScreenContent(
                                transaction = loadedTransaction,
                                transactionHistory = transactionHistory,
                                topUpTransactions = topUpTransactions,
                                scheduledTransactions = scheduledTransactions,
                                scheduledTransactionsLoadingState = scheduledTransactionsLoadingState,
                                isRetrying = isRetrying,
                                isMarkingAsSuccessful = isMarkingAsSuccessful,
                                onRetry = { viewModel.retryTransaction(it.id) },
                                onMarkAsSuccessful = { viewModel.markTransactionAsSuccessful(it.id) },
                                onDelete = { showDeleteDialog = true },
                                onReschedule = {
                                    navController.navigate(
                                        Route.RescheduleTransaction.name.replace(
                                            "{transactionId}",
                                            transactionId.toString()
                                        )
                                    )
                                },
                                onViewTransaction = {
                                    navController.navigate("transactions/${it.id}")
                                },
                                onTapOffer = {
                                    navController.navigate(
                                        Route.Offers.details(it.id)
                                    )
                                },
                                onTapCustomer = {
                                    navController.navigate(
                                        Route.Customers.details(it.phone)
                                    )
                                },
                            )
                        }
                    } ?: TransactionDetailsStatusContent(
                        modifier = Modifier.align(Alignment.TopCenter),
                        message = TRANSACTION_NOT_FOUND_MESSAGE,
                        onGoBack = onBackClick,
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Transaction") },
            text = {
                when (deleteState) {
                    is DeleteState.Failed -> Text("Error: ${(deleteState as DeleteState.Failed).error}")
                    else -> Text("Are you sure you want to delete this transaction?")
                }
            },
            confirmButton = {
                OutlinedButton(
                    enabled = when (deleteState) {
                        DeleteState.Deleting -> false
                        else -> true
                    },
                    onClick = { viewModel.deleteTransaction() }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

}

@Composable
private fun TransactionDetailsStatusContent(
    modifier: Modifier = Modifier,
    message: String? = null,
    showLoading: Boolean = false,
    onGoBack: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .padding(top = 48.dp)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (showLoading) {
            CircularProgressIndicator()
            Text(
                text = "Loading transaction...",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        } else if (message != null) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            onGoBack?.let { goBack ->
                OutlinedButton(onClick = goBack) {
                    Text("Go back")
                }
            }
        }
    }
}

@Composable
fun TransactionDetailsScreenContent(
    transaction: Transaction,
    transactionHistory: List<TransactionHistoryEntry> = emptyList(),
    topUpTransactions: List<Transaction> = emptyList(),
    scheduledTransactions: List<Transaction>,
    scheduledTransactionsLoadingState: LoadingState = LoadingState.Idle,
    isRetrying: Boolean,
    isMarkingAsSuccessful: Boolean = false,
    onRetry: (Transaction) -> Unit,
    onMarkAsSuccessful: (Transaction) -> Unit = {},
    onDelete: () -> Unit,
    onReschedule: (Transaction) -> Unit,
    onViewTransaction: (Transaction) -> Unit,
    onTapOffer: (Offer) -> Unit = {},
    onTapCustomer: (Customer) -> Unit = {},
) {
    Column {
        InfoCard(
            transaction = transaction,
            transactionHistory = transactionHistory,
            topUpTransactions = topUpTransactions,
            isRetrying = isRetrying,
            isMarkingAsSuccessful = isMarkingAsSuccessful,
            onRetry = onRetry,
            onMarkAsSuccessful = onMarkAsSuccessful,
            onDelete = { onDelete() },
            onReschedule = { onReschedule(transaction) },
            onTapOffer = onTapOffer,
            onTapCustomer = onTapCustomer
        )

        transaction.rescheduleInfo?.takeIf {
            transaction.status == TransactionStatus.RESCHEDULED && it.rescheduleMode == RescheduleMode.ONCE
        }?.let {
            RescheduleText(it.time)
        }

        ScheduledTransactionsSection(
            loadingState = scheduledTransactionsLoadingState,
            scheduledTransactions = scheduledTransactions,
            onRetry = onRetry,
            onViewTransaction = onViewTransaction
        )
    }
}

@Composable
private fun RescheduleText(time: Long) {
    Spacer(modifier = Modifier.height(16.dp))
    Text(buildAnnotatedString {
        withStyle(
            style = SpanStyle(
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        ) {
            append("Rescheduled to ")
        }

        withStyle(
            style = SpanStyle(
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.secondary
            )
        ) {
            append(formatDateTime(time))
        }
    })
}

@Composable
private fun ScheduledTransactionsSection(
    loadingState: LoadingState,
    scheduledTransactions: List<Transaction>,
    onRetry: (Transaction) -> Unit,
    onViewTransaction: (Transaction) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        when (loadingState) {
            is LoadingState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            is LoadingState.Failure -> {
                Text(
                    text = "Failed to load scheduled transactions: ${loadingState.error}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(8.dp)
                )
            }

            is LoadingState.Success, LoadingState.Idle -> {
                if (scheduledTransactions.isNotEmpty()) {
                    Text("Rescheduled To")
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(scheduledTransactions) { transaction ->
                            ScheduledTransactionItem(
                                transaction = transaction,
                                onClick = { onViewTransaction(transaction) },
                                onRetry = { onRetry(transaction) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TransactionDetailsScreenPreview() {
    val offer = Offer(
        id = UUID.randomUUID(),
        name = "2GB for 2 Hours",
        ussdCode = "*188*2*1*BH*1#",
        price = 30,
        type = OfferType.DATA
    )
    val transaction = Transaction(
        id = UUID.randomUUID(),
        mpesaCode = "TAJKSU7S7BT",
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
        status = TransactionStatus.SCHEDULED,
        offer = offer,
        rescheduleInfo = RescheduleInfo(
            time = System.currentTimeMillis()
        )
    )

    TransactionDetailsScreenContent(
        transaction = transaction,
        scheduledTransactions = listOf(transaction),
        scheduledTransactionsLoadingState = LoadingState.Loading,
        isRetrying = true,
        isMarkingAsSuccessful = false,
        onRetry = {},
        onMarkAsSuccessful = {},
        onDelete = {},
        onReschedule = {},
        onViewTransaction = {},
    )
}