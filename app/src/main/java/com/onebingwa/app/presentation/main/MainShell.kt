package com.onebingwa.app.presentation.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.home.components.PowerControl
import com.onebingwa.app.home.components.controlStatusLabel
import com.onebingwa.app.home.screens.HomeScreen
import com.onebingwa.app.home.viewmodels.HomeViewModel
import com.onebingwa.app.presentation.theme.StatusRunning
import com.onebingwa.app.presentation.theme.StatusStopped

@Composable
fun MainShell(
    onOpenProfile: () -> Unit,
    onOpenScanJoin: () -> Unit,
    onOpenAccessibilityGuide: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel(),
) {
    val appState by homeViewModel.appState.collectAsState()
    val isTogglingApp by homeViewModel.isTogglingApp.collectAsState()
    val message by homeViewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var powerModalState by remember { mutableStateOf<AppState?>(null) }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            homeViewModel.clearMessage()
        }
    }

    val modalState = powerModalState
    if (modalState == AppState.STATE_RUNNING || modalState == AppState.STATE_PAUSED) {
        val running = modalState == AppState.STATE_RUNNING
        AlertDialog(
            onDismissRequest = { powerModalState = null },
            title = { Text(if (running) "Pause or stop?" else "Resume or stop?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        powerModalState = null
                        if (running) homeViewModel.pauseApp() else homeViewModel.resumeApp()
                    },
                ) {
                    Text(if (running) "Pause" else "Resume")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        powerModalState = null
                        homeViewModel.stopApp()
                    },
                ) {
                    Text("Stop")
                }
            },
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            MainBottomBar(
                appState = appState,
                isToggling = isTogglingApp,
                onShortPress = {
                    when (appState) {
                        AppState.STATE_PAUSED -> homeViewModel.resumeApp()
                        AppState.STATE_STOPPED -> homeViewModel.startApp()
                        AppState.STATE_RUNNING -> Unit
                    }
                },
                onLongPress = {
                    when (appState) {
                        AppState.STATE_STOPPED -> homeViewModel.startApp()
                        AppState.STATE_RUNNING,
                        AppState.STATE_PAUSED,
                        -> powerModalState = appState
                    }
                },
            )
        },
    ) { innerPadding ->
        HomeScreen(
            onOpenProfile = onOpenProfile,
            onOpenScanJoin = onOpenScanJoin,
            onOpenAccessibilityGuide = onOpenAccessibilityGuide,
            viewModel = homeViewModel,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
        )
    }
}

@Composable
private fun MainBottomBar(
    appState: AppState,
    isToggling: Boolean,
    onShortPress: () -> Unit,
    onLongPress: () -> Unit,
) {
    val statusLabel = appState.controlStatusLabel()
    val statusColor = when (appState) {
        AppState.STATE_RUNNING -> StatusRunning
        AppState.STATE_PAUSED -> Color(0xFFF9A825)
        AppState.STATE_STOPPED -> StatusStopped
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        PowerControl(
                            appState = appState,
                            onShortPress = onShortPress,
                            onLongPress = onLongPress,
                            enabled = !isToggling,
                        )
                        if (isToggling) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor,
                    )
                }
            }
        }
    }
}
