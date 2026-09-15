package com.onebingwa.app.shell.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.utils.PermissionHelper
import com.onebingwa.app.home.components.PowerControl
import com.onebingwa.app.home.components.controlStatusLabel
import com.onebingwa.app.home.screens.HomeScreen
import com.onebingwa.app.home.viewmodels.HomeViewModel
import com.onebingwa.app.shell.theme.StatusRunning
import com.onebingwa.app.shell.theme.StatusStopped

@Composable
fun MainShell(
    onOpenProfile: () -> Unit,
    onOpenScanJoin: () -> Unit,
    onOpenAccessibilityGuide: () -> Unit,
    onOpenSmsPermissionGuide: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel(),
) {
    val appState by homeViewModel.appState.collectAsState()
    val isTogglingApp by homeViewModel.isTogglingApp.collectAsState()
    val message by homeViewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var powerModalState by remember { mutableStateOf<AppState?>(null) }

    fun ensureOverlayPermission() {
        if (!PermissionHelper.canDrawOverlays(context)) {
            PermissionHelper.openOverlayPermissionSettings(context)
        }
    }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            homeViewModel.clearMessage()
        }
    }

    // Dismiss stale menu if app state changes out from under it.
    LaunchedEffect(appState) {
        val modal = powerModalState ?: return@LaunchedEffect
        if (modal != appState) powerModalState = null
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            // Drawn above content by Scaffold — list scrolls underneath.
            PowerControlFab(
                appState = appState,
                isToggling = isTogglingApp,
                powerModalState = powerModalState,
                onDismissPowerMenu = { powerModalState = null },
                onShortPress = {
                    when (appState) {
                        AppState.STATE_PAUSED -> {
                            ensureOverlayPermission()
                            homeViewModel.resumeApp()
                        }
                        AppState.STATE_STOPPED -> {
                            ensureOverlayPermission()
                            homeViewModel.startApp()
                        }
                        AppState.STATE_RUNNING -> Unit
                    }
                },
                onLongPress = {
                    when (appState) {
                        AppState.STATE_STOPPED -> {
                            ensureOverlayPermission()
                            homeViewModel.startApp()
                        }
                        AppState.STATE_RUNNING,
                        AppState.STATE_PAUSED,
                            -> powerModalState = appState
                    }
                },
                onPauseOrResume = {
                    val running = powerModalState == AppState.STATE_RUNNING
                    powerModalState = null
                    if (running) {
                        homeViewModel.pauseApp()
                    } else {
                        ensureOverlayPermission()
                        homeViewModel.resumeApp()
                    }
                },
                onStop = {
                    powerModalState = null
                    homeViewModel.stopApp()
                },
            )
        },
    ) { _ ->
        // No bottom padding from FAB — transactions fill the screen and scroll under it.
        HomeScreen(
            onOpenProfile = onOpenProfile,
            onOpenScanJoin = onOpenScanJoin,
            onOpenAccessibilityGuide = onOpenAccessibilityGuide,
            onOpenSmsPermissionGuide = onOpenSmsPermissionGuide,
            viewModel = homeViewModel,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        )
    }
}

@Composable
private fun PowerControlFab(
    appState: AppState,
    isToggling: Boolean,
    powerModalState: AppState?,
    onDismissPowerMenu: () -> Unit,
    onShortPress: () -> Unit,
    onLongPress: () -> Unit,
    onPauseOrResume: () -> Unit,
    onStop: () -> Unit,
) {
    val statusLabel = appState.controlStatusLabel()
    val statusColor = when (appState) {
        AppState.STATE_RUNNING -> StatusRunning
        AppState.STATE_PAUSED -> Color(0xFFF9A825)
        AppState.STATE_STOPPED -> StatusStopped
    }
    val showMenu =
        powerModalState == AppState.STATE_RUNNING || powerModalState == AppState.STATE_PAUSED
    val running = powerModalState == AppState.STATE_RUNNING
    val density = LocalDensity.current
    val menuGapPx = with(density) { 10.dp.roundToPx() }
    val menuPositionProvider = remember(menuGapPx) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val x = anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
                val y = anchorBounds.top - popupContentSize.height - menuGapPx
                return IntOffset(x = x.coerceAtLeast(0), y = y.coerceAtLeast(0))
            }
        }
    }

    // Transparent chrome: only the control floats at bottom center (no bar/surface).
    Column(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (showMenu) {
                Popup(
                    popupPositionProvider = menuPositionProvider,
                    onDismissRequest = onDismissPowerMenu,
                    properties = PopupProperties(
                        focusable = true,
                        dismissOnBackPress = true,
                        dismissOnClickOutside = true,
                    ),
                ) {
                    PowerControlMenu(
                        running = running,
                        onPauseOrResume = onPauseOrResume,
                        onStop = onStop,
                    )
                }
            }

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

@Composable
private fun PowerControlMenu(
    running: Boolean,
    onPauseOrResume: () -> Unit,
    onStop: () -> Unit,
) {
    val error = MaterialTheme.colorScheme.error
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier
                .widthIn(min = 180.dp)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = onStop,
                colors = ButtonDefaults.textButtonColors(contentColor = error),
            ) {
                Text(
                    text = "Stop",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
            TextButton(onClick = onPauseOrResume) {
                Text(
                    text = if (running) "Pause" else "Resume",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
