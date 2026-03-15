package com.example.bingwahybrid.presentation.transactions.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction.Companion.isAutoRenewalTransaction
import com.example.bingwahybrid.presentation.offers.dto.DurationFilter
import com.example.bingwahybrid.presentation.offers.dto.FilterChipState
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.ui.components.DurationFilterChips
import com.example.bingwahybrid.presentation.ui.components.SearchBox
import com.example.bingwahybrid.presentation.transactions.components.TransactionList
import com.example.bingwahybrid.presentation.transactions.components.TransactionsFilterChips
import com.example.bingwahybrid.presentation.transactions.dto.TransactionSource
import com.example.bingwahybrid.presentation.transactions.viewmodel.TransactionsViewModel

@Composable
fun TransactionsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: TransactionsViewModel = hiltViewModel(),
    initialStatus: String? = null,
    initialDuration: String? = null,
) {
    val isSearching by viewModel.isSearching.collectAsState()
    val selectionMode by viewModel.selectionMode.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    var requestFocus by remember { mutableStateOf(false) }
    val showSearch by viewModel.showSearch.collectAsState()

    val selectedChip by viewModel.selectedChip.collectAsState()
    val selectedDurationFilterChip by viewModel.selectedDurationFilterChip.collectAsState()
    val liveTransactions by viewModel.liveTransactions.collectAsState()
    val searchedTransactions by viewModel.searchedTransactions.collectAsState()
    val selectedTransactions by viewModel.selectedTransactions.collectAsState()
    val pagedTransactions = viewModel.pagedTransactions.collectAsLazyPagingItems()

    LaunchedEffect(initialStatus, initialDuration) {
        // Initialize filter and duration chips
        initialStatus?.let {
            TransactionStatus.fromString(it)?.let { status ->
                val chip = when (status) {
                    TransactionStatus.SUCCESS -> FilterChipState.Successful
                    TransactionStatus.PENDING_AWAITING_COMMISSION -> FilterChipState.AwaitingCommission
                    TransactionStatus.FAILED,
                    TransactionStatus.FAILED_ALREADY_RECOMMENDED,
                    TransactionStatus.FAILED_OFFER_DEACTIVATED -> FilterChipState.Failed
                    TransactionStatus.SCHEDULED -> FilterChipState.Pending
                    TransactionStatus.UNMATCHED -> FilterChipState.Unmatched
                    TransactionStatus.RESCHEDULED -> FilterChipState.Scheduled
                    TransactionStatus.ENGAGE_BOT_ACTIVE -> FilterChipState.EngageBot
                    else -> null
                }
                chip?.let(viewModel::setSelectedChip)
            }
        }

        initialDuration?.let {
            val duration = when (it.lowercase()) {
                "today" -> DurationFilter.Today
                "yesterday" -> DurationFilter.Yesterday
                "last7days" -> DurationFilter.Last7Days
                "last30days" -> DurationFilter.Last30Days
                else -> null
            }
            duration?.let(viewModel::setSelectedDurationFilterChip)
        }
    }

    Scaffold(
        topBar = {
            TransactionsTopBar(
                isSearching = showSearch,
                searchText = searchText,
                viewModel = viewModel,
                requestFocus = requestFocus,
                onGoBack = {
                    viewModel.stopSearch()
                    navController.popBackStack()
                },
                onStartSearch = {
                    requestFocus = true
                    viewModel.startSearch()
                },
                onExitSearch = viewModel::stopSearch,
                selectionMode = selectionMode,
                selectedCount = selectedTransactions.size,
                onExitSelectionMode = viewModel::stopSelectionMode,
                onActionClicked = { action ->
                    when (action) {
                        "retry" -> viewModel.retryFailedSelected()
                        "delete" -> viewModel.deleteSelected()
                        "select_all" -> {
                            // Determine which transactions are visible
                            val visibleItems = when {
                                showSearch -> searchedTransactions
                                selectedChip is FilterChipState.Live -> liveTransactions
                                else -> (0 until pagedTransactions.itemCount).mapNotNull { pagedTransactions[it] }
                            }
                            viewModel.selectAllVisibleTransactions(visibleItems)
                        }
                    }
                },
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(horizontal = 16.dp)
                .padding(paddingValues)
        ) {
            // SEARCH STATE
            if (showSearch) {
                when {
                    isSearching -> LoadingState(isSearching = true)
                    searchedTransactions.isEmpty() -> EmptyState(
                        selectedChip = selectedChip,
                        isSearching = true,
                        searchQuery = searchText
                    )

                    else -> TransactionList(
                        source = TransactionSource.ListSource(searchedTransactions),
                        selectionMode = selectionMode,
                        selectedTransactions = selectedTransactions,
                        onLongPress = { transaction ->
                            viewModel.startSelectionMode()
                            viewModel.toggleSelectedTransaction(transaction)
                        },
                        onSelectToggle = { viewModel.toggleSelectedTransaction(it) },
                        onTransactionClick = { navController.navigate("transactions/${it.id}") },
                        onRetry = { viewModel.retryTransaction(it) }
                    )
                }
                return@Scaffold
            }

            // FILTER SECTION
            TransactionsFilterSection(selectedChip, selectedDurationFilterChip, viewModel)
            Spacer(modifier = Modifier.height(8.dp))

            // MAIN LIST
            val source: TransactionSource = when (selectedChip) {
                is FilterChipState.Live -> TransactionSource.ListSource(liveTransactions)
                else -> TransactionSource.PagingSource(pagedTransactions)
            }

            val isSourceEmpty = when (source) {
                is TransactionSource.ListSource -> source.items.isEmpty()
                is TransactionSource.PagingSource -> source.items.itemCount == 0
            }

            if (isSourceEmpty) {
                EmptyState(selectedChip = selectedChip)
            } else {
                TransactionList(
                    source = source,
                    selectionMode = selectionMode,
                    selectedTransactions = selectedTransactions,
                    onLongPress = { transaction ->
                        viewModel.startSelectionMode()
                        viewModel.toggleSelectedTransaction(transaction)
                    },
                    onSelectToggle = { viewModel.toggleSelectedTransaction(it) },
                    onTransactionClick = { transaction ->
                        navController.navigate(
                            Route.TransactionDetails.name
                                .replace("{transactionId}", transaction.id.toString())
                                .replace(
                                    "{hasScheduledTransactions}",
                                    transaction.isAutoRenewalTransaction().toString()
                                )
                        )
                    },
                    onRetry = { viewModel.retryTransaction(it) }
                )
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
    selectionMode: Boolean,
    selectedCount: Int,
    onStartSearch: () -> Unit,
    onGoBack: () -> Unit,
    onExitSearch: () -> Unit,
    onExitSelectionMode: () -> Unit,
    onActionClicked: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            when {
                selectionMode -> Text("$selectedCount selected")
                isSearching -> {
                    SearchBox(
                        searchText = searchText,
                        onSearchTextChange = viewModel::updateSearchQuery,
                        onCloseSearch = {
                            viewModel.clearSearch()
                        },
                        onBackPress = onExitSearch,
                        requestFocus = requestFocus,
                        placeholder = "Search by M-Pesa code, phone or customer's name"
                    )
                }

                else -> Text("Transactions")
            }
        },
        navigationIcon = {
            if (!isSearching) {
                IconButton(onClick = {
                    if (selectionMode) {
                        onExitSelectionMode()
                    } else {
                        onGoBack()
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        },
        actions = {
            when {
                selectionMode -> {
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Select All") },
                            onClick = {
                                expanded = false
                                onActionClicked("select_all")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Retry") },
                            onClick = {
                                expanded = false
                                onActionClicked("retry")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            onClick = {
                                expanded = false
                                onActionClicked("delete")
                            }
                        )
                    }
                }

                !isSearching -> {
                    IconButton(onClick = { onStartSearch() }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }

                else -> Spacer(modifier = Modifier.width(16.dp))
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
private fun EmptyState(
    modifier: Modifier = Modifier,
    selectedChip: FilterChipState,
    isSearching: Boolean = false,
    searchQuery: String = "",
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (!isSearching || searchQuery.isNotBlank()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(top = 48.dp)
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = if (isSearching) Icons.Default.Search else Icons.Default.Inbox,
                    contentDescription = null,
                    modifier = Modifier.padding(bottom = 8.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (isSearching) {
                        "No results found for \"$searchQuery\""
                    } else {
                        when (selectedChip) {
                            is FilterChipState.Live -> "No live transactions"
                            is FilterChipState.All -> "No transactions found"
                            is FilterChipState.Successful -> "No successful transactions"
                            is FilterChipState.AwaitingCommission -> "No pending commission transactions"
                            is FilterChipState.Failed -> "No failed transactions"
                            is FilterChipState.Pending -> "No pending transactions"
                            is FilterChipState.Unmatched -> "No unmatched transactions"
                            is FilterChipState.Scheduled -> "No scheduled transactions"
                            is FilterChipState.EngageBot -> "No EngageBot transactions"
                            is FilterChipState.SiteLink -> "No SiteLink transactions"
                        }
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun LoadingState(
    modifier: Modifier = Modifier,
    isSearching: Boolean = false,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(top = 48.dp)
                .padding(16.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.padding(bottom = 8.dp),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (isSearching) "Searching..." else "Loading transactions...",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}