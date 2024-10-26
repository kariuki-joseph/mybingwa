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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.ui.components.InfoCard
import com.example.bingwahybrid.ui.viewmodel.TransactionDetailsViewModel
import java.util.UUID

import androidx.activity.compose.BackHandler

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
    var showRescheduleBottomSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = showRescheduleBottomSheet) {
        showRescheduleBottomSheet = false
    }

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
        transactionDetails?.let { details ->
            InfoCard(
                modifier = modifier.padding(paddingValues),
                transactionDTO = details,
                onCopy = { /*TODO*/ },
                onRetry = { /*TODO*/ },
                onReschedule = { showRescheduleBottomSheet = true }
            )
        }
    }

    if (showRescheduleBottomSheet) {
        RescheduleBottomSheet(
            onDismiss = { showRescheduleBottomSheet = false }
        )
    }
}