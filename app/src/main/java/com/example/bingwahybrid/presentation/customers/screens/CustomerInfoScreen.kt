package com.example.bingwahybrid.presentation.customers.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.customers.components.CustomerInfoBody
import com.example.bingwahybrid.presentation.customers.components.CustomerInfoTopBarActions
import com.example.bingwahybrid.presentation.customers.components.DeleteCustomerConfirmationDialog
import com.example.bingwahybrid.presentation.customers.viewmodel.CustomerInfoViewModel
import com.example.bingwahybrid.presentation.navigation.Route

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerInfoScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    customerPhone: String,
    viewModel: CustomerInfoViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val customer by viewModel.customer.collectAsState()
    val loadingState by viewModel.loadingState.collectAsState()
    val isActionLoading by viewModel.isActionLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val deleteSuccess by viewModel.deleteSuccess.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(customerPhone) {
        viewModel.loadCustomer(customerPhone)
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    LaunchedEffect(successMessage) {
        successMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    LaunchedEffect(deleteSuccess) {
        if (deleteSuccess) {
            navController.popBackStack()
            viewModel.resetDeleteSuccess()
        }
    }

    val showTopBarActions = customer != null &&
        (loadingState is LoadingState.Success || loadingState is LoadingState.Idle)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customer Info") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (showTopBarActions) {
                        customer?.let { loadedCustomer ->
                            CustomerInfoTopBarActions(
                                customer = loadedCustomer,
                                isActionLoading = isActionLoading,
                                onToggleBlock = { viewModel.toggleBlockStatus() },
                                onDeleteClick = { showDeleteDialog = true },
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        CustomerInfoBody(
            modifier = modifier.padding(paddingValues),
            loadingState = loadingState,
            customer = customer,
            isActionLoading = isActionLoading,
            onEdit = { loadedCustomer ->
                navController.navigate(Route.Customers.edit(loadedCustomer.phone))
            },
            onGoBack = { navController.popBackStack() },
        )
    }

    DeleteCustomerConfirmationDialog(
        showDialog = showDeleteDialog,
        onConfirm = {
            showDeleteDialog = false
            viewModel.deleteCustomer()
        },
        onDismiss = { showDeleteDialog = false },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Customer Info Screen")
@Composable
private fun CustomerInfoScreenPreview() {
    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Customer Info") },
                    navigationIcon = {
                        IconButton(onClick = {}) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    actions = {
                        CustomerInfoTopBarActions(
                            customer = Customer(
                                id = 1,
                                stableId = java.util.UUID.randomUUID(),
                                name = "John Doe",
                                phone = "0712345678",
                            ),
                            isActionLoading = false,
                            onToggleBlock = {},
                            onDeleteClick = {},
                        )
                    }
                )
            }
        ) { paddingValues ->
            CustomerInfoBody(
                modifier = Modifier.padding(paddingValues),
                loadingState = LoadingState.Success(""),
                customer = Customer(
                    id = 1,
                    stableId = java.util.UUID.randomUUID(),
                    name = "John Doe",
                    phone = "0712345678",
                ),
                isActionLoading = false,
                onEdit = {},
            )
        }
    }
}
