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
import com.example.bingwahybrid.presentation.customers.components.NewContactForm
import com.example.bingwahybrid.presentation.customers.viewmodel.NewContactViewModel
import com.example.bingwahybrid.presentation.navigation.Route

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewContactScreen(
    navController: NavHostController,
    viewModel: NewContactViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val name by viewModel.name.collectAsState()
    val phone by viewModel.phone.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val savedCustomerPhone by viewModel.savedCustomerPhone.collectAsState()

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetErrorMessage()
        }
    }

    LaunchedEffect(savedCustomerPhone) {
        savedCustomerPhone?.let { customerPhone ->
            viewModel.resetSavedCustomerPhone()
            navController.navigate(Route.Customers.details(customerPhone)) {
                popUpTo(Route.NewContact.name) { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(Route.NewContact.title) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            NewContactForm(
                name = name,
                phone = phone,
                isSaving = isSaving,
                onNameChanged = { viewModel.onNameChanged(it) },
                onPhoneChanged = { viewModel.onPhoneChanged(it) },
                onSave = { viewModel.saveContact() },
            )
        }
    }
}
