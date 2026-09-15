package com.onebingwa.app.shell.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import com.onebingwa.app.profile.presentation.ProfileScreen
import com.onebingwa.app.settings.presentation.AccessibilityInfoScreen
import com.onebingwa.app.settings.presentation.SmsPermissionInfoScreen
import com.onebingwa.app.worker.presentation.screens.ScanJoinScreen

@Composable
fun AppNavGraph(navigator: AppNavigator) {
    BackHandler(enabled = navigator.canPop) {
        navigator.pop()
    }

    when (navigator.current) {
        Screen.Splash -> {
            SplashScreen(
                onNavigateHome = {
                    navigator.replaceAll(Screen.Main)
                },
            )
        }
        Screen.Main -> {
            MainShell(
                onOpenProfile = { navigator.push(Screen.Profile) },
                onOpenScanJoin = { navigator.push(Screen.ScanJoin) },
                onOpenAccessibilityGuide = { navigator.push(Screen.AccessibilityInfo) },
                onOpenSmsPermissionGuide = { navigator.push(Screen.SmsPermissionInfo) },
            )
        }
        Screen.ScanJoin -> {
            ScanJoinScreen(
                onBack = { navigator.pop() },
                onJoined = { navigator.pop() },
            )
        }
        Screen.Profile -> {
            ProfileScreen(
                onBack = { navigator.pop() },
            )
        }
        Screen.AccessibilityInfo -> {
            AccessibilityInfoScreen(
                onBack = { navigator.pop() },
                onEnabled = { navigator.pop() },
            )
        }
        Screen.SmsPermissionInfo -> {
            SmsPermissionInfoScreen(
                onBack = { navigator.pop() },
                onGranted = { navigator.pop() },
            )
        }
    }
}
