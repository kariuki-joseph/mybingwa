package com.example.bingwahybrid.presentation.ui.screens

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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.bingwahybrid.presentation.ui.components.DurationFilterChips
import com.example.bingwahybrid.presentation.ui.components.SearchBox
import com.example.bingwahybrid.presentation.ui.components.TransactionItem
import com.example.bingwahybrid.presentation.ui.components.TransactionsFilterChips
import com.example.bingwahybrid.presentation.viewmodel.TransactionsViewModel

@OptIn(ExperimentalMaterial3Api::class)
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
    val transactions by viewModel.filteredTransactions.collectAsState()
    val liveTransactions by viewModel.liveTransactions.collectAsState()
    val searchedTransactions by viewModel.searchedTransactions.collectAsState()

    val pagedTransactions = viewModel.pagedTransactions.collectAsLazyPagingItems()

    Scaffold(
        topBar = {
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 16.dp)
                        )
                    } else {
                        Text("Transactions")
                    }
                },
                navigationIcon = {
                    if (!isSearching) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    if (!isSearching) {
                        IconButton(onClick = {
                            viewModel.startSearch()
                            requestFocus = true
                        }) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(horizontal = 16.dp)
                .padding(paddingValues)
        ) {
            if (!isSearching) {
                TransactionsFilterChips(
                    onChipSelected = { chip -> viewModel.setSelectedChip(chip) },
                    selectedChip = selectedChip,
                )
                HorizontalDivider()
                DurationFilterChips(
                    selectedChip = selectedDurationFilterChip,
                    onChipSelected = {
                        viewModel.setSelectedDurationFilterChip(it)
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (pagedTransactions.loadState.refresh is LoadState.Error) {
                Text(
                    "There was an error loading transactions. Please try again",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            if (pagedTransactions.loadState.refresh is LoadState.Loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(
                        count = pagedTransactions.itemCount,
                        key = pagedTransactions.itemKey { it.id }
                    ) { index ->
                        val transaction = pagedTransactions[index]
                        if (transaction != null) {
                            TransactionItem(
                                transaction = transaction,
                                onClick = { navController.navigate("transactions/${it.id}") },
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
}