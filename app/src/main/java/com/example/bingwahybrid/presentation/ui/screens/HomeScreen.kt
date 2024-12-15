package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.enums.StatisticsBoxType
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.ui.components.FilterChips
import com.example.bingwahybrid.presentation.ui.components.StatisticsBox
import com.example.bingwahybrid.presentation.ui.components.TransactionList
import com.example.bingwahybrid.presentation.viewmodel.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
        .padding(vertical = 8.dp, horizontal = 16.dp),
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val transactions by viewModel.filteredTransactions.collectAsState()
    val agentFirstName by viewModel.agentFirstName.collectAsState()
    val greetings by viewModel.greetings.collectAsState()
    val selectedChip by viewModel.selectedChip.collectAsState()
    val successCount by viewModel.successCount.collectAsState()
    val failedCount by viewModel.failedCount.collectAsState()
    val unmatchedCount by viewModel.unmatchedCount.collectAsState()
    val scheduledCount by viewModel.scheduledCount.collectAsState()
    val isAppActive by viewModel.isAppActive.collectAsState()
    val countdownTime by viewModel.countdownTimer.collectAsState()

    // Format the remaining time as hours, minutes, and seconds
    val hours = (countdownTime / (1000 * 60 * 60)) % 24
    val minutes = (countdownTime / (1000 * 60)) % 60
    val seconds = (countdownTime / 1000) % 60

    var showStopAppWarningDialog by remember { mutableStateOf(false) }
    val logoutSuccess by viewModel.logoutSuccess.collectAsState()

    LaunchedEffect(logoutSuccess) {
        if (logoutSuccess) {
            SnackbarManager.showMessage(scope, "Logout Success")
            withContext(Dispatchers.Main){
                navController.navigate(Route.Login.name){
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }


    DrawerScaffoldScreen(
        navController = navController,
        topBarTitle = "$greetings, $agentFirstName",
        onLogout = { viewModel.logoutUser() }
    ) {
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        if (isAppActive) {
                            showStopAppWarningDialog = true
                        } else {
                            viewModel.toggleAppState()
                        }
                    },
                    modifier = Modifier
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = if (isAppActive) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = if (isAppActive) "Stop App" else "Start App"
                    )
                }
            }
        ) { paddingValues ->
            Column(modifier = modifier.padding(paddingValues)) {
                Row(
                    modifier = modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                ) {
                    StatisticsBox(
                        label = "Successful",
                        value = successCount.toString(),
                        boxType = StatisticsBoxType.SUCCESSFUL
                    )
                    StatisticsBox(
                        label = "Failed",
                        value = failedCount.toString(),
                        boxType = StatisticsBoxType.FAILED
                    )
                    StatisticsBox(
                        label = "Tokens",
                        value = if(countdownTime > 0) String.format("%02d:%02d:%02d", hours, minutes, seconds)  else "Subscription expired!",
                        boxType = StatisticsBoxType.TOKENS
                    )
                }
                FilterChips(
                    onChipSelected = { chip -> viewModel.onChipSelected(chip) },
                    selectedChip = selectedChip,
                    successCount = successCount,
                    failedCount = failedCount,
                    unmatchedCount = unmatchedCount,
                    scheduledCount = scheduledCount
                )
                Spacer(modifier = Modifier.height(16.dp))
                TransactionList(transactions = transactions,
                    onTransactionClick = {
                    navController.navigate("transactions/${it.id}")
                },
                    onRetry = { transaction -> viewModel.retryTransaction(transaction)}
                    )
            }
        }
    }


    if (showStopAppWarningDialog) {
        AlertDialog(
            onDismissRequest = { showStopAppWarningDialog = false },
            title = { Text(text = "Stop App") },
            text = { Text(text = "This action will stop the processing of ussd requests for this app until you start again") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.toggleAppState()
                    showStopAppWarningDialog = false
                }) {
                    Text(text = "Stop")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStopAppWarningDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
