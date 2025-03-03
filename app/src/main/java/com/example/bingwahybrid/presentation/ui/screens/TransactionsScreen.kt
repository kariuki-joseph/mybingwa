package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.Transaction.Companion.isAutoRenewalTransaction
import com.example.bingwahybrid.presentation.dto.DurationFilter
import com.example.bingwahybrid.presentation.dto.FilterChipState
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.ui.components.DurationFilterChips
import com.example.bingwahybrid.presentation.ui.components.SearchBox
import com.example.bingwahybrid.presentation.ui.components.TransactionItem
import com.example.bingwahybrid.presentation.ui.components.TransactionList
import com.example.bingwahybrid.presentation.ui.components.TransactionsFilterChips
import com.example.bingwahybrid.presentation.viewmodel.TransactionsViewModel

@Composable
fun TransactionsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: TransactionsViewModel = hiltViewModel(),
) {
    val isSearching by viewModel.isSearching.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    var requestFocus by remember { mutableStateOf(false) }

    val selectedChip by viewModel.selectedChip.collectAsState()
    val selectedDurationFilterChip by viewModel.selectedDurationFilterChip.collectAsState()
    val liveTransactions by viewModel.liveTransactions.collectAsState()
    val searchedTransactions by viewModel.searchedTransactions.collectAsState()

    val pagedTransactions = viewModel.pagedTransactions.collectAsLazyPagingItems()
    Scaffold(
        topBar = {
            TransactionsTopBar(isSearching, searchText, viewModel, requestFocus,
                onGoBack = {
                    viewModel.stopSearch()
                    navController.popBackStack()
                },
                onStartSearch = {
                    requestFocus = true
                    viewModel.startSearch()
                })
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(horizontal = 16.dp)
                .padding(paddingValues)
        ) {
            if (isSearching) {
                TransactionList(
                    transactions = searchedTransactions,
                    onTransactionClick = { navController.navigate("transactions/${it.id}") },
                    onRetry = { viewModel.retryTransaction(it) }
                )
                return@Scaffold
            }

            TransactionsFilterSection(selectedChip, selectedDurationFilterChip, viewModel)
            Spacer(modifier = Modifier.height(8.dp))

            when (selectedChip) {
                is FilterChipState.Live -> TransactionList(
                    transactions = liveTransactions,
                    onTransactionClick = { navController.navigate("transactions/${it.id}") },
                    onRetry = { viewModel.retryTransaction(it) }
                )

                else -> TransactionPagingList(pagedTransactions, navController, viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionsTopBar(
    isSearching: Boolean,
    searchText: String,
    viewModel: TransactionsViewModel,
    requestFocus: Boolean,
    onStartSearch: () -> Unit,
    onGoBack: () -> Unit,
) {
    TopAppBar(
        title = {
            if (isSearching) {
                SearchBox(
                    searchText = searchText,
                    onSearchTextChange = {
                        viewModel.updateSearchQuery(it)
                        viewModel.searchTransactions(it)
                    },
                    onCloseSearch = { viewModel.clearSearch() },
                    onBackPress = { viewModel.stopSearch() },
                    requestFocus = requestFocus,
                    placeholder = "Search by M-Pesa code, phone or customer's name"
                )
                Spacer(modifier = Modifier.width(4.dp))
            } else {
                Text("Transactions")
            }
        },
        navigationIcon = {
            if (!isSearching) {
                IconButton(onClick = { onGoBack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        },
        actions = {
            if (!isSearching) {
                IconButton(onClick = { onStartSearch() }) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
            } else {
                Spacer(modifier = Modifier.width(16.dp))
            }
        }
    )
}

@Composable
private fun TransactionsFilterSection(
    selectedChip: FilterChipState,
    selectedDurationFilterChip: DurationFilter?,
    viewModel: TransactionsViewModel,
) {
    TransactionsFilterChips(
        onChipSelected = { viewModel.setSelectedChip(it) },
        selectedChip = selectedChip
    )
    HorizontalDivider()
    DurationFilterChips(
        selectedChip = selectedDurationFilterChip,
        onChipSelected = { viewModel.setSelectedDurationFilterChip(it) }
    )
}

@Composable
private fun TransactionPagingList(
    pagedTransactions: LazyPagingItems<Transaction>,
    navController: NavHostController,
    viewModel: TransactionsViewModel,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        ) {
            if (pagedTransactions.loadState.refresh is LoadState.Loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = if (pagedTransactions.loadState.refresh is LoadState.Loading) MaterialTheme.colorScheme.primary.copy(
                        alpha = 0.2f
                    ) else Color.Transparent,
                    trackColor = Color.Transparent,
                )
            }
        }

        when (pagedTransactions.loadState.refresh) {
            is LoadState.Error -> Text(
                "There was an error loading transactions. Please try again",
                style = MaterialTheme.typography.bodyLarge
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(
                    count = pagedTransactions.itemCount,
                    key = pagedTransactions.itemKey { it.id }
                ) { index ->
                    pagedTransactions[index]?.let { t ->
                        TransactionItem(
                            transaction = t,
                            onClick = {
                                navController.navigate(
                                    Route.TransactionDetails.name.replace(
                                        "{transactionId}",
                                        t.id.toString()
                                    )
                                        .replace(
                                            "{hasScheduledTransactions}",
                                            t.isAutoRenewalTransaction().toString()
                                        )
                                )
                            },
                            onRetry = { t -> viewModel.retryTransaction(t) }
                        )
                    }
                }

                item {
                    if (pagedTransactions.loadState.append is LoadState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}