package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.presentation.dto.TransactionDTO
import com.example.bingwahybrid.presentation.ui.components.InfoCard
import com.example.bingwahybrid.presentation.viewmodel.TransactionDetailsViewModel
import com.example.bingwahybrid.domain.utils.SnackbarManager
import kotlinx.coroutines.launch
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
    val scope = rememberCoroutineScope()
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    )

    var showDeleteDialog by remember { mutableStateOf(false) }
    val onDeleteSuccess by viewModel.onDeleteSuccess.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    val transactionDetails by viewModel.transactionDetails.collectAsState()
    var selectedTransactionDetails by remember { mutableStateOf<TransactionDTO?>(null) }

    LaunchedEffect(transactionId) {
        viewModel.loadTransactionDetails(transactionId)
    }
    LaunchedEffect(onDeleteSuccess) {
        if (onDeleteSuccess) {
            navController.popBackStack()
        }
    }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Transaction Details") }, navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        })
    }) { paddingValues ->
        transactionDetails?.let { details ->
            InfoCard(modifier = modifier.padding(paddingValues),
                transactionDTO = details,
                onCopy = { /*TODO*/ },
                onRetry = { viewModel.retryOffer() },
                onDelete = { showDeleteDialog = true },
                onReschedule = {
                    selectedTransactionDetails = details

                    scope.launch {
                        if (!scaffoldState.bottomSheetState.isVisible) {
                            scaffoldState.bottomSheetState.expand()
                        } else {
                            scaffoldState.bottomSheetState.hide()
                        }
                    }
                })
        }
    }

    selectedTransactionDetails?.let { details ->
        RescheduleBottomSheet(
            transactionDetails = details,
            onDismiss = {
                scope.launch {
                    if (!scaffoldState.bottomSheetState.isVisible) {
                        scaffoldState.bottomSheetState.expand()
                    } else {
                        scaffoldState.bottomSheetState.hide()
                    }
                }
            },
            scaffoldState = scaffoldState,
        )
    }

    if (showDeleteDialog) {
        AlertDialog(onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Transaction") },
            text = { Text("Are you sure you want to delete this transaction?") },
            confirmButton = {
                OutlinedButton(onClick = {
                    viewModel.deleteTransaction()
                    showDeleteDialog = false
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            })
    }
}