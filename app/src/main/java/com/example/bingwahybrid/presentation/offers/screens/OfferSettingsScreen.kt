package com.example.bingwahybrid.presentation.offers.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.bingwahybrid.domain.offers.model.isBingwaOffer
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.offers.components.Incrementer
import com.example.bingwahybrid.presentation.offers.components.MyTimePickerDialog
import com.example.bingwahybrid.presentation.offers.viewmodel.OfferSettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferSettingsScreen(
    modifier: Modifier = Modifier,
    offerId: UUID,
    navController: NavHostController,
    viewModel: OfferSettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val currentOffer by viewModel.currentOffer.collectAsState()
    val showOfferActions by viewModel.showOfferActions.collectAsState()
    val isCustomStrictModeEnabled by viewModel.isCustomStrictModeEnabled.collectAsState()


    val scope = rememberCoroutineScope()

    val currentBackStackEntry by navController.currentBackStackEntryAsState()

    LaunchedEffect(offerId) {
        viewModel.loadOffer(offerId)
    }

    LaunchedEffect(currentBackStackEntry) {
        viewModel.reloadOffer()
    }

    LaunchedEffect(state.errorMessage) {
        if (state.errorMessage != null) {
            SnackbarManager.showMessage(scope, state.errorMessage!!)
            viewModel.clearErrorMessage()
        }
    }

    val strictModeSubtitle = if (isCustomStrictModeEnabled) {
        currentOffer?.completionMessage?.takeIf { it.isNotBlank() }
            ?: "Only mark successful on receiving completion SMS"
    } else {
        "Only mark successful on receiving completion SMS"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Offer Settings")
                },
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
                })
        }) { paddingValues ->

        LazyColumn(
            modifier = modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {

            if (currentOffer?.isBingwaOffer() == true) {
                item {
                    CollapsibleSection(
                        title = "Auto Reschedule",
                        subtitle = "Reschedule already recommended offers to run the following day",
                        toggleable = true,
                        checked = state.autoReschedule,
                        onCheckedChange = { viewModel.updateAutoReschedule(it) }
                    ) {
                        if (state.autoReschedule) {
                            var showDialog by remember { mutableStateOf(false) }

                            OutlinedTextField(
                                value = "${state.autoRescheduleRunTime} Hrs",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Retry Tomorrow At") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showDialog = true },
                            )

                            if (showDialog) {
                                MyTimePickerDialog(
                                    onDismissRequest = { showDialog = false },
                                    initialTime = state.autoRescheduleRunTime,
                                    onTimeSelected = { timeString ->
                                        viewModel.updateRescheduleTime(timeString)
                                        showDialog = false
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    HorizontalDivider()
                }
            }

            item {
                CollapsibleSection(
                    title = "USSD Timeout",
                    subtitle = "Set a higher timeout when in low network coverage areas",
                    initiallyExpanded = true
                ) {
                    Incrementer(
                        label = "Timeout (seconds)",
                        value = state.ussdTimeoutSeconds,
                        onIncrement = {
                            val current = state.ussdTimeoutSeconds
                            viewModel.updateUssdTimeout(current + 1)
                        },
                        onDecrement = {
                            val current = state.ussdTimeoutSeconds
                            viewModel.updateUssdTimeout((current - 1).coerceAtLeast(0))
                        },
                    )
                }
            }

            item {
                HorizontalDivider()
            }

            item {
                CollapsibleSection(
                    title = "Auto Retry",
                    subtitle = "Retry failed requests automatically",
                    toggleable = true,
                    checked = state.autoRetry,
                    onCheckedChange = { viewModel.updateAutoRetry(it) }
                ) {
                    if (state.autoRetry) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Incrementer(
                                modifier = Modifier.weight(1f),
                                label = "Retry Interval (minutes)",
                                value = state.retryIntervalMins,
                                onIncrement = { viewModel.updateRetryInterval(state.retryIntervalMins + 1) },
                                onDecrement = {
                                    viewModel.updateRetryInterval(
                                        (state.retryIntervalMins - 1).coerceAtLeast(
                                            0
                                        )
                                    )
                                },
                                enabled = state.retryIntervalMins > 1
                            )

                            Incrementer(
                                modifier = Modifier.weight(1f),
                                label = "Number of Retries",
                                value = state.numberOfRetries,
                                onIncrement = { viewModel.updateNumberOfRetries(state.numberOfRetries + 1) },
                                onDecrement = {
                                    viewModel.updateNumberOfRetries(state.numberOfRetries - 1)
                                },
                            )
                        }
                    }
                }
            }

            item {
                HorizontalDivider()
            }

            item {
                SettingSwitch(
                    title = "Auto Retry Connection Problems",
                    subtitle = "Automatically retry when connection issues occur",
                    checked = state.autoRetryConnectionProblems,
                    onCheckedChange = { viewModel.updateAutoRetryConnectionProblems(it) })
            }

            item {
                HorizontalDivider()
            }

            item {
                if (isCustomStrictModeEnabled) {
                    SettingSwitchNavigateRow(
                        title = "Strict Mode",
                        subtitle = strictModeSubtitle,
                        checked = state.strictMode,
                        onNavigate = {
                            navController.navigate(Route.Offers.completionMessage(offerId.toString()))
                        },
                        onCheckedChange = { enabled ->
                            if (enabled && currentOffer?.canEnableStrictMode() != true) {
                                navController.navigate(
                                    Route.Offers.completionMessage(offerId.toString())
                                )
                            } else {
                                viewModel.updateStrictMode(enabled)
                            }
                        },
                    )
                } else {
                    SettingSwitch(
                        title = "Strict Mode",
                        subtitle = strictModeSubtitle,
                        checked = state.strictMode,
                        onCheckedChange = { enabled ->
                            if (enabled && currentOffer?.isBingwaOffer() != true) {
                                return@SettingSwitch
                            }
                            viewModel.updateStrictMode(enabled)
                        },
                    )
                }
            }

            if (showOfferActions) {
                item {
                    HorizontalDivider()
                }

                item {
                    SettingNavigateRow(
                        title = "Actions",
                        subtitle = "Run additional offers based on processing results",
                        onClick = {
                            navController.navigate(Route.Offers.actions(offerId.toString()))
                        },
                    )
                }
            }

            item {
                state.errorMessage?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SettingNavigateRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier
                .padding(start = 4.dp, end = 8.dp)
                .size(16.dp),
        )
    }
}

@Composable
fun SettingSwitchNavigateRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onNavigate: () -> Unit,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .defaultMinSize(minHeight = 56.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 56.dp)
                .clickable(onClick = onNavigate),
        ) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        LargeTouchSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .defaultMinSize(minHeight = 56.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        LargeTouchSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
private fun LargeTouchSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.sizeIn(
            minWidth = 48.dp,
            minHeight = 48.dp,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.scale(0.8f),
        )
    }
}

@Composable
fun CollapsibleSection(
    title: String,
    subtitle: String,
    initiallyExpanded: Boolean = false,
    toggleable: Boolean = false,
    checked: Boolean = true,
    onCheckedChange: (Boolean) -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }

    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .clickable { if (!toggleable) expanded = !expanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = Int.MAX_VALUE,
                )
            }
            if (toggleable) {
                LargeTouchSwitch(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    modifier = Modifier.padding(start = 8.dp),
                )
            } else {
                Box(
                    modifier = Modifier.sizeIn(
                        minWidth = 48.dp,
                        minHeight = 48.dp,
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                    )
                }
            }
        }
        if ((toggleable && checked) || (!toggleable && expanded)) {
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}


@Preview(showBackground = true)
@Composable
fun P() {
    Row {
        SettingNavigateRow(
            title = "Actions",
            subtitle = "Run additional offers based on processing results",
            onClick = {}
        )
    }
}