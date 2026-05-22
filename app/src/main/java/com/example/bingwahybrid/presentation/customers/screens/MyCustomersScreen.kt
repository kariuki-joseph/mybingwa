package com.example.bingwahybrid.presentation.customers.screens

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.presentation.customers.components.CustomersListContent
import com.example.bingwahybrid.presentation.customers.viewmodel.CustomersViewModel
import com.example.bingwahybrid.presentation.navigation.Route

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCustomersScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController? = null,
    viewModel: CustomersViewModel = hiltViewModel(),
) {
    val customers by viewModel.customers.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customer Balances") },
                navigationIcon = {
                    IconButton(onClick = { navController?.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        CustomersListContent(
            modifier = modifier.padding(paddingValues),
            customers = customers,
            onCustomerClick = { customer ->
                navController?.navigate(Route.Customers.details(customer.phone))
            }
        )
    }
}
