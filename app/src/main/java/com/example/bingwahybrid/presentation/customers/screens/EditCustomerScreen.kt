package com.example.bingwahybrid.presentation.customers.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.customers.components.EditCustomerForm
import com.example.bingwahybrid.presentation.customers.viewmodel.CustomersViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCustomerScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: CustomersViewModel = hiltViewModel(),
    customerPhone: String,
) {
    val scope = rememberCoroutineScope()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val editSuccess by viewModel.editSuccess.collectAsState()
    val deleteSuccess by viewModel.deleteSuccess.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val displayCustomerName by viewModel.displayCustomerName.collectAsState()

    LaunchedEffect(customerPhone) {
        if (customerPhone.isNotEmpty()) {
            viewModel.loadCustomerByPhone(customerPhone)
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            SnackbarManager.showMessage(scope, it)
        }
    }

    LaunchedEffect(successMessage) {
        successMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    LaunchedEffect(editSuccess) {
        if (editSuccess) {
            navController.popBackStack()
            viewModel.resetEditSuccess()
        }
    }

    LaunchedEffect(deleteSuccess) {
        if (deleteSuccess) {
            navController.popBackStack()
            viewModel.resetDeleteSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Customer") },
                navigationIcon = {
                    IconButton(onClick = {
                        scope.launch {
                            withContext(Dispatchers.Main) {
                                navController.popBackStack()
                            }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            EditCustomerForm(
                displayCustomerName = displayCustomerName,
                customerPhone = customerPhone,
                deleteSuccess = deleteSuccess,
                isLoading = isLoading,
                onCustomerNameChanged = { viewModel.onCustomerNameChanged(it) },
                onSave = { viewModel.updateCustomer() },
                onDelete = { viewModel.deleteCustomer() },
            )
        }
    }
}
