package com.onebingwa.app.presentation.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.layout.WindowInsets
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.presentation.home.HomeScreen
import com.onebingwa.app.presentation.home.HomeViewModel
import com.onebingwa.app.presentation.navigation.Route
import com.onebingwa.app.presentation.settings.SettingsScreen
import com.onebingwa.app.presentation.theme.SafaricomGreen
import com.onebingwa.app.presentation.theme.StatusRunning
import com.onebingwa.app.presentation.theme.StatusStopped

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
    val isRunning = appState == AppState.STATE_RUNNING

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            homeViewModel.clearMessage()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            MainBottomBar(
                currentRoute = currentRoute,
                isRunning = isRunning,
                isToggling = isTogglingApp,
                onHomeClick = {
                    tabNavController.navigate(Route.Home.path) {
                        popUpTo(tabNavController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onSettingsClick = {
                    tabNavController.navigate(Route.Settings.path) {
                        popUpTo(tabNavController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onToggleClick = {
                    if (isRunning) homeViewModel.stopApp() else homeViewModel.startApp()
                },
            )
        },
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = Route.Home.path,
            modifier = Modifier
                .fillMaxSize()
                // Only reserve space for the bottom bar — avoid status-bar / top inset padding.
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            composable(Route.Home.path) {
                HomeScreen(
                    onOpenProfile = onOpenProfile,
                    viewModel = homeViewModel,
                )
            }
            composable(Route.Settings.path) {
                SettingsScreen(
                    onOpenAccessibilityGuide = onOpenAccessibilityGuide,
                )
            }
        }
    }
}

@Composable
private fun MainBottomBar(
    currentRoute: String?,
    isRunning: Boolean,
    isToggling: Boolean,
    onHomeClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onToggleClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(width = 1.dp, color = MaterialTheme.colorScheme.outline)
            .padding(horizontal = 8.dp, vertical = 4.dp),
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
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(if (isRunning) Color(0xFF1F2933) else SafaricomGreen)
                    .clickable(enabled = !isToggling, onClick = onToggleClick),
                contentAlignment = Alignment.Center,
            ) {
                if (isToggling) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = Color.White,
                    )
                } else {
                    Icon(
                        imageVector = if (isRunning) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = if (isRunning) "Stop" else "Start",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isRunning) "Running" else "Stopped",
                style = MaterialTheme.typography.labelMedium,
                color = if (isRunning) StatusRunning else StatusStopped,
            )
        }

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            BottomNavItem(
                label = "Settings",
                selected = currentRoute == Route.Settings.path,
                selectedIcon = Icons.Outlined.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                onClick = onSettingsClick,
            )
        }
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
