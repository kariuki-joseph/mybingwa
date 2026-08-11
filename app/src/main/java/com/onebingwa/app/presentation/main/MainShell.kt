package com.onebingwa.app.presentation.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.presentation.apikeys.ApiKeysScreen
import com.onebingwa.app.presentation.components.PowerControl
import com.onebingwa.app.presentation.devices.DevicesScreen
import com.onebingwa.app.presentation.home.HomeScreen
import com.onebingwa.app.presentation.home.HomeViewModel
import com.onebingwa.app.presentation.navigation.Route
import com.onebingwa.app.presentation.offers.OffersScreen
import com.onebingwa.app.presentation.settings.SettingsScreen
import com.onebingwa.app.presentation.theme.StatusRunning
import com.onebingwa.app.presentation.theme.StatusStopped
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainShell(
    onOpenProfile: () -> Unit,
    onOpenAccessibilityGuide: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel(),
) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val appState by homeViewModel.appState.collectAsState()
    val isTogglingApp by homeViewModel.isTogglingApp.collectAsState()
    val message by homeViewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showMoreMenu by remember { mutableStateOf(false) }
    var showStopConfirm by remember { mutableStateOf(false) }
    val moreSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    fun navigateToTab(path: String) {
        tabNavController.navigate(path) {
            popUpTo(tabNavController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun dismissMoreMenu(onDismissed: () -> Unit = {}) {
        scope.launch {
            moreSheetState.hide()
            showMoreMenu = false
            onDismissed()
        }
    }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            homeViewModel.clearMessage()
        }
    }

    if (showStopConfirm) {
        AlertDialog(
            onDismissRequest = { showStopConfirm = false },
            title = { Text("Stop the app?") },
            text = {
                Text(
                    "You are about to stop the app completely. " +
                        "No more transactions will be recorded until you start it again.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showStopConfirm = false
                        homeViewModel.stopApp()
                    },
                ) {
                    Text("Stop")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStopConfirm = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            MainBottomBar(
                currentRoute = currentRoute,
                appState = appState,
                isToggling = isTogglingApp,
                onHomeClick = { navigateToTab(Route.Home.path) },
                onMoreClick = { showMoreMenu = true },
                onShortPress = {
                    if (appState == AppState.STATE_PAUSED) homeViewModel.resumeApp()
                },
                onLongPress = {
                    when (appState) {
                        AppState.STATE_STOPPED -> homeViewModel.startApp()
                        AppState.STATE_RUNNING -> homeViewModel.pauseApp()
                        AppState.STATE_PAUSED -> showStopConfirm = true
                    }
                },
            )
        },
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = Route.Home.path,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            composable(Route.Home.path) {
                HomeScreen(
                    onOpenProfile = onOpenProfile,
                    viewModel = homeViewModel,
                )
            }
            composable(Route.Offers.path) {
                OffersScreen()
            }
            composable(Route.Devices.path) {
                DevicesScreen()
            }
            composable(Route.ApiKeys.path) {
                ApiKeysScreen()
            }
            composable(Route.Settings.path) {
                SettingsScreen(
                    onOpenAccessibilityGuide = onOpenAccessibilityGuide,
                )
            }
        }
    }

    if (showMoreMenu) {
        ModalBottomSheet(
            onDismissRequest = { showMoreMenu = false },
            sheetState = moreSheetState,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 4.dp, bottom = 32.dp),
            ) {
                Text(
                    text = "More",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MoreGridItem(
                        label = "Offers",
                        icon = Icons.Outlined.LocalOffer,
                        selected = currentRoute == Route.Offers.path,
                        onClick = {
                            dismissMoreMenu { navigateToTab(Route.Offers.path) }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    MoreGridItem(
                        label = "Devices",
                        icon = Icons.Outlined.Devices,
                        selected = currentRoute == Route.Devices.path,
                        onClick = {
                            dismissMoreMenu { navigateToTab(Route.Devices.path) }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    MoreGridItem(
                        label = "API Keys",
                        icon = Icons.Outlined.Key,
                        selected = currentRoute == Route.ApiKeys.path,
                        onClick = {
                            dismissMoreMenu { navigateToTab(Route.ApiKeys.path) }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MoreGridItem(
                        label = "Settings",
                        icon = Icons.Outlined.Settings,
                        selected = currentRoute == Route.Settings.path,
                        onClick = {
                            dismissMoreMenu { navigateToTab(Route.Settings.path) }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MainBottomBar(
    currentRoute: String?,
    appState: AppState,
    isToggling: Boolean,
    onHomeClick: () -> Unit,
    onMoreClick: () -> Unit,
    onShortPress: () -> Unit,
    onLongPress: () -> Unit,
) {
    val moreSelected = currentRoute == Route.Offers.path ||
        currentRoute == Route.Devices.path ||
        currentRoute == Route.ApiKeys.path ||
        currentRoute == Route.Settings.path

    val statusLabel = when (appState) {
        AppState.STATE_RUNNING -> "Running"
        AppState.STATE_PAUSED -> "Paused"
        AppState.STATE_STOPPED -> "Stopped"
    }
    val statusColor = when (appState) {
        AppState.STATE_RUNNING -> StatusRunning
        AppState.STATE_PAUSED -> Color(0xFFF9A825)
        AppState.STATE_STOPPED -> StatusStopped
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(width = 1.dp, color = MaterialTheme.colorScheme.outline)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            BottomNavItem(
                label = "Home",
                selected = currentRoute == Route.Home.path,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                onClick = onHomeClick,
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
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

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            BottomNavItem(
                label = "More",
                selected = moreSelected,
                selectedIcon = Icons.Filled.MoreHoriz,
                unselectedIcon = Icons.Outlined.MoreHoriz,
                onClick = onMoreClick,
            )
        }
    }
}

@Composable
private fun MoreGridItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(112.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .border(
                width = 1.dp,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline
                },
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(32.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = tint,
        )
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
) {
    val tint = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
        )
    }
}
