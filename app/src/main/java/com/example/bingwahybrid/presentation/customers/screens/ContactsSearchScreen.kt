package com.example.bingwahybrid.presentation.customers.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.presentation.customers.components.ContactsSearchContent
import com.example.bingwahybrid.presentation.customers.components.DeleteCustomerConfirmationDialog
import com.example.bingwahybrid.presentation.customers.viewmodel.ContactsSearchViewModel
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.ui.components.SearchBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsSearchScreen(
    navController: NavHostController,
    viewModel: ContactsSearchViewModel = hiltViewModel(),
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSearchDebouncing by viewModel.isSearchDebouncing.collectAsState()
    val selectionMode by viewModel.selectionMode.collectAsState()
    val selectedCustomerPhones by viewModel.selectedCustomerPhones.collectAsState()
    val isDeleting by viewModel.isDeleting.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    val selectedCount = selectedCustomerPhones.size
    var menuExpanded by remember { mutableStateOf(false) }
    var hasRequestedInitialFocus by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (selectionMode) {
                        Text("$selectedCount selected")
                    } else {
                        SearchBox(
                            searchText = searchQuery,
                            onSearchTextChange = { viewModel.updateSearchQuery(it) },
                            onCloseSearch = { viewModel.clearSearchQuery() },
                            onBackPress = { navController.popBackStack() },
                            placeholder = "Search name or number",
                            requestFocus = !hasRequestedInitialFocus,
                            onFocusRequested = { hasRequestedInitialFocus = true },
                        )
                    }
                },
                navigationIcon = {
                    if (selectionMode) {
                        IconButton(onClick = { viewModel.exitSelectionMode() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Cancel selection",
                            )
                        }
                    }
                },
                actions = {
                    if (selectionMode) {
                        IconButton(
                            onClick = { menuExpanded = true },
                            enabled = !isDeleting,
                        ) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                        }

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Select All") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.DoneAll,
                                        contentDescription = null,
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.selectAllVisibleCustomers(customers)
                                },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Delete",
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    if (selectedCount > 0) {
                                        showDeleteDialog = true
                                    }
                                },
                                enabled = selectedCount > 0 && !isDeleting,
                            )
                        }
                    }
                },
            )
        }
    ) { paddingValues ->
        ContactsSearchContent(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            customers = customers,
            searchQuery = searchQuery,
            isLoading = isLoading,
            isSearchDebouncing = isSearchDebouncing,
            selectionMode = selectionMode,
            selectedCustomerPhones = selectedCustomerPhones,
            onNewContactClick = {
                navController.navigate(Route.Customers.newContact())
            },
            onCustomerClick = { customer ->
                if (selectionMode) {
                    viewModel.onCustomerClick(customer)
                } else {
                    navController.navigate(Route.Customers.details(customer.phone))
                }
            },
            onCustomerLongPress = { customer ->
                viewModel.onCustomerLongPress(customer)
            },
        )
    }

    DeleteCustomerConfirmationDialog(
        showDialog = showDeleteDialog,
        selectedCount = selectedCount,
        onConfirm = {
            showDeleteDialog = false
            viewModel.deleteSelectedCustomers(onComplete = {})
        },
        onDismiss = { showDeleteDialog = false },
    )
}
