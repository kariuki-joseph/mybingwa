package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.enums.AccountHealthStatus
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.StartupState
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction.Companion.isAutoRenewalTransaction
import com.example.bingwahybrid.domain.updates.enums.UpdateState
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.enums.StatisticsBoxType
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.ui.components.BalanceStatisticsBox
import com.example.bingwahybrid.presentation.ui.components.Dot
import com.example.bingwahybrid.presentation.ui.components.LongPressFloatingActionButton
import com.example.bingwahybrid.presentation.ui.components.StatisticsBox
import com.example.bingwahybrid.presentation.ui.components.StatisticsGraph
import com.example.bingwahybrid.presentation.transactions.components.TransactionList
import com.example.bingwahybrid.presentation.transactions.dto.TransactionSource
import com.example.bingwahybrid.presentation.viewmodel.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun HomeScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val transactions by viewModel.liveTransactions.collectAsState()
    val agentFirstName by viewModel.agentFirstName.collectAsState()
    val greetings by viewModel.greetings.collectAsState()
    val successCount by viewModel.successCount.collectAsState()
    val failedCount by viewModel.failedCount.collectAsState()
    val appState by viewModel.appState.collectAsState()
    val processingMode by viewModel.processingMode.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val subscriptionLimit by viewModel.subscriptionLimit.collectAsState()
    val activeSubscriptionType by viewModel.activeSubscriptionType.collectAsState()
    val agentCommissions by viewModel.agentCommissions.collectAsState()
    val accountHealthStatus by viewModel.accountHealthStatus.collectAsState()
    val startupState by viewModel.startupState.collectAsState()

    val transactionsAmount by viewModel.airtimeUsedToday.collectAsState()
    val airtimeBalance by viewModel.airtimeBalance.collectAsState()
    val isTransactionsHidden by viewModel.isTransactionsHidden.collectAsState()
    val isAirtimeHidden by viewModel.isAirtimeHidden.collectAsState()
    val balanceLoadingState by viewModel.balanceLoadingState.collectAsState()

    val remainingTime = remember(subscriptionLimit, activeSubscriptionType) {
        when (activeSubscriptionType) {
            SubscriptionType.UNLIMITED -> {
                if (subscriptionLimit > 0) {
                    val totalHours = subscriptionLimit / (1000 * 60 * 60)
                    val minutes = (subscriptionLimit / (1000 * 60)) % 60

                    if (totalHours >= 24) {
                        val days = totalHours / 24
                        val hours = totalHours % 24
                        String.format(Locale.getDefault(), "%dd %02dh", days, hours)
                    } else {
                        String.format(Locale.getDefault(), "%02dh %02dmin", totalHours, minutes)
                    }
                } else {
                    "Expired"
                }
            }

            SubscriptionType.LIMITED -> subscriptionLimit.toString()
            else -> "Expired"
        }
    }

    var showStopAppWarningDialog by remember { mutableStateOf(false) }
    val logoutSuccess by viewModel.logoutSuccess.collectAsState()
    val snackBarMessage by viewModel.snackBarMessage.collectAsState()
    val updateState by viewModel.updateState.collectAsState()
    var showUpdateAppDialog by remember { mutableStateOf(false) }

    when (updateState) {
        is UpdateState.UpdateRequired -> {
            if ((updateState as UpdateState.UpdateRequired).isMandatory) {
                showUpdateAppDialog = true
            }
        }

        UpdateState.UpToDate -> {
            showUpdateAppDialog = false
        }

        else -> {}
    }

    LaunchedEffect(accountHealthStatus) {
        when (accountHealthStatus) {
            AccountHealthStatus.HEALTHY -> {}
            else -> {
                navController.navigate(Route.Login.name) {
                    popUpTo(Route.Login.name) {
                        inclusive = true
                    }
                }
            }
        }
    }
    LaunchedEffect(logoutSuccess) {
        if (logoutSuccess) {
            SnackbarManager.showMessage(scope, "Logout Success")
            withContext(Dispatchers.Main) {
                navController.navigate(Route.Login.name) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    LaunchedEffect(snackBarMessage) {
        snackBarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackBarMessage()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        DrawerScaffoldScreen(
            navController = navController,
            topBarTitle = "$greetings,",
            subText = "$agentFirstName",
            onLogout = { viewModel.logoutUser() }
        ) {

            Column(
                modifier = modifier
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (processingMode) {
                            ProcessingMode.EXPRESS -> "Express Mode"
                            ProcessingMode.HYBRID -> "Hybrid Mode"
                            ProcessingMode.ADVANCED -> "Advanced Mode"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { navController.navigate(Route.Settings.name) }
                            .padding(vertical = 4.dp, horizontal = 8.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Dot(
                        color = when {
                            isConnected -> Color.Green
                            else -> MaterialTheme.colorScheme.error
                        }
                    )
                }
                Row(
                    modifier = modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatisticsBox(
                        label = "Successful",
                        value = successCount.toString(),
                        boxType = StatisticsBoxType.SUCCESSFUL,
                        onClick = {
                            navController.navigate(
                                Route.Transactions.withStatus(
                                    TransactionStatus.SUCCESS,
                                    "today"
                                )
                            )
                        }
                    )
                    StatisticsBox(
                        label = "Failed",
                        value = failedCount.toString(),
                        boxType = StatisticsBoxType.FAILED,
                        onClick = {
                            navController.navigate(
                                Route.Transactions.withStatus(
                                    TransactionStatus.FAILED,
                                    "today"
                                )
                            )
                        }
                    )

                    StatisticsBox(
                        label = "Tokens",
                        value = remainingTime,
                        boxType = StatisticsBoxType.TOKENS,
                        onClick = {
                            navController.navigate(Route.MySubscription.name)
                        }
                    )
                }

                BalanceStatisticsBox(
                    modifier = Modifier.fillMaxWidth(),
                    airtimeUsedToday = transactionsAmount,
                    airtimeBalance = airtimeBalance,
                    isTransactionsHidden = isTransactionsHidden,
                    isAirtimeHidden = isAirtimeHidden,
                    loadingState = balanceLoadingState,
                    onToggleTransactionsVisibility = { viewModel.onToggleTransactionsVisibility() },
                    onToggleAirtimeVisibility = {
                        viewModel.onToggleAirtimeVisibility()
                    },
                    onRefreshBalance = {
                        viewModel.refreshBalance()
                    }
                )

                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                        .fillMaxWidth()
                        .height(150.dp),
                ) {
                    StatisticsGraph(agentCommissions = agentCommissions)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "Recent Transactions",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.secondary
                        )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "All",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.secondary
                        ),
                    )
                    IconButton(
                        onClick = {
                            navController.navigate(Route.Transactions.simple())
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "All Transactions",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(8.dp)
                                .width(40.dp)
                        )
                    }
                }
                if (transactions.isEmpty()) {
                    EmptyTransactionsState()
                } else {
                    TransactionList(
                        source = TransactionSource.ListSource(transactions),
                        autoScroll = true,
                        onTransactionClick = {
                            navController.navigate(
                                Route.TransactionDetails.name.replace(
                                    "{transactionId}",
                                    it.id.toString()
                                )
                                    .replace(
                                        "{hasScheduledTransactions}",
                                        it.isAutoRenewalTransaction().toString()
                                    )
                            )
                        },
                        onRetry = { transaction -> viewModel.retryTransaction(transaction) }
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 32.dp, end = 16.dp)
        ) {
            if (appState == AppState.STATE_PAUSED) {
                LongPressFloatingActionButton(
                    onClick = {
                        viewModel.testSetting()
                    },
                    onLongPress = {
                        showStopAppWarningDialog = true
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    containerColor = Color.Transparent
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Long press to Stop App"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            LongPressFloatingActionButton(
                onClick = {},
                onLongPress = {
                    viewModel.toggleAppState()
                },
                modifier = Modifier.align(Alignment.CenterHorizontally),
                containerColor = Color.Transparent,
                onLongPressStart = { viewModel.onLongPressStart() },
                shouldCancel = startupState is StartupState.Error
            ) {
                when (startupState) {
                    StartupState.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }

                    else -> {
                        Icon(
                            modifier = Modifier.size(28.dp),
                            imageVector = if (appState == AppState.STATE_RUNNING) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (appState == AppState.STATE_RUNNING) "Long press to Pause App" else "Long press to Resume App",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

        }
    }

    if (showStopAppWarningDialog) {
        AlertDialog(
            onDismissRequest = { showStopAppWarningDialog = false },
            title = { Text(text = "Stop App") },
            text = { Text(text = "When the app is stopped, no transactions will be recorded until you start the app again") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.stopApp()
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

    if (showUpdateAppDialog) {
        ShowUpdateDialog(
            updateState = updateState,
            onDismiss = { viewModel.hideShowUpdateDialog() },
            onUpdate = { viewModel.updateApp() }
        )
    }
}


@Composable
private fun EmptyTransactionsState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Your most recent transactions will appear here",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ShowUpdateDialog(
    updateState: UpdateState,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("App Update") },
        text = {
            Text(
                when (updateState) {
                    is UpdateState.UpdateRequired -> {
                        val updateRequired = updateState
                        if (updateRequired.apkUrl.isBlank()) {
                            "A new version (${updateRequired.versionCode}) is available. Please connect to the internet to download the update."
                        } else {
                            "A new version is available. We advise you deactivate/remove the SIM card receiving messages to avoid missed transactions"
                        }
                    }

                    is UpdateState.Downloading -> "Downloading Update. Please wait."
                    else -> "A new version is available. Please update for better experience."
                }
            )
        },
        confirmButton = {
            Button(onClick = onUpdate) {
                Text(
                    text = when (updateState) {
                        is UpdateState.Downloading -> "Downloading..."
                        else -> "Update"
                    }, style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                modifier = Modifier.wrapContentHeight(),
                onClick = onDismiss,
            ) {
                Text(
                    "Later", style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    )
}
