package com.example.bingwahybrid.ui.screens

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
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.ui.components.InfoCard
import com.example.bingwahybrid.ui.viewmodel.TransactionDetailsViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: TransactionDetailsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = { navController.popBackStack() },
    transactionId: UUID,
) {
    LaunchedEffect(transactionId) {
        viewModel.loadTransactionDetails(transactionId)
    }

    val transactionDetails by viewModel.transactionDetails.collectAsState()
    val customer by viewModel.customer.collectAsState()
    val transaction by viewModel.transaction.collectAsState()
    val offer by viewModel.offer.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transaction Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->

        if (transactionDetails != null && customer != null && transaction != null && offer != null) {
            InfoCard(
                modifier = modifier.padding(paddingValues),
                transactionDetails = transactionDetails!!,
                customer = customer!!,
                transaction = transaction!!,
                offer = offer!!
            )
        }
    }
}