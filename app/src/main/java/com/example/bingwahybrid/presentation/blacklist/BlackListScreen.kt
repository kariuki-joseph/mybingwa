package com.example.bingwahybrid.presentation.blacklist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.presentation.ui.components.SearchBox
import com.example.bingwahybrid.presentation.blacklist.viewmodel.BlackListViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlackListScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: BlackListViewModel = hiltViewModel(),
) {
    val blackListedCustomers by viewModel.blackList.collectAsState()
    val searchedCustomers by viewModel.searchedCustomers.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    when {
                        isSearching -> SearchBox(
                            searchText = searchQuery,
                            onSearchTextChange = { viewModel.updateSearchQuery(it) },
                            onCloseSearch = { viewModel.clearSearch() },
                            onBackPress = { viewModel.stopSearch() },
                            placeholder = "Search by phone number or name",
                            requestFocus = true
                        )

                        else -> Text("Blacklisted Customers")
                    }
                },
                navigationIcon = {
                    if (!isSearching) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )

        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (isSearching) {
                        viewModel.stopSearch()
                    } else {
                        viewModel.startSearch()
                    }
                }
            ) {
                Icon(
                    imageVector = if (isSearching) Icons.Default.Close else Icons.Default.Add,
                    contentDescription = if (isSearching) "Close Search" else "Start Search"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            if (isSearching) {
                CustomerList(
                    customers = searchedCustomers,
                    onBlacklist = { viewModel.addToBlackList(it.phone) },
                    blackListedCustomers = blackListedCustomers
                )
            } else {
                BlackListedCustomers(
                    blackListedCustomers = blackListedCustomers,
                    onRemoveFromBlacklist = { viewModel.removeFromBlackList(it.phone) }
                )
            }
        }
    }
}

@Composable
fun CustomerList(
    customers: List<Customer>,
    onBlacklist: (Customer) -> Unit,
    blackListedCustomers: List<Customer>,
) {
    LazyColumn {
        items(customers) { customer ->
            CustomerItem(
                customer = customer,
                isBlacklisted = blackListedCustomers.any { it.phone == customer.phone },
                onBlacklist = onBlacklist
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun CustomerItem(
    customer: Customer,
    isBlacklisted: Boolean,
    onBlacklist: (Customer) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = customer.name, style = MaterialTheme.typography.titleMedium)
            Text(text = customer.phone, style = MaterialTheme.typography.bodySmall)
        }
        if (!isBlacklisted) {
            FilledTonalButton(
                onClick = { onBlacklist(customer) },
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text("Blacklist")
            }
        } else {
            Text(
                text = "Blacklisted",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Composable
fun BlackListedCustomers(
    blackListedCustomers: List<Customer>,
    onRemoveFromBlacklist: (Customer) -> Unit,
) {
    if (blackListedCustomers.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "You have not blacklisted any customer",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn {
            items(blackListedCustomers) { customer ->
                BlackListedCustomerItem(
                    customer = customer,
                    onRemoveFromBlacklist = onRemoveFromBlacklist
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            item {
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

@Composable
fun BlackListedCustomerItem(
    customer: Customer,
    onRemoveFromBlacklist: (Customer) -> Unit,
) {
    val clipboardManager = LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = customer.name, style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = customer.phone, style = MaterialTheme.typography.bodySmall)
                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(customer.phone))
                        isCopied = true
                        scope.launch {
                            delay(2000)
                            isCopied = false
                        }
                    },
                    modifier = Modifier.padding(start = 0.dp)
                ) {
                    Icon(
                        imageVector = if (isCopied) Icons.Filled.Check else Icons.Default.ContentCopy,
                        contentDescription = if (isCopied) "Copied" else "Copy",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        TextButton(onClick = { onRemoveFromBlacklist(customer) }) {
            Text("Remove")
        }
    }
}