package com.onebingwa.app.shell.presentation

/**
 * Top-level destinations for the in-app back stack.
 * Maps 1:1 from the former Jetpack Navigation routes.
 */
sealed interface Screen {
    data object Splash : Screen
    data object Main : Screen
    data object Profile : Screen
    data object ScanJoin : Screen
    data object AccessibilityInfo : Screen
    data object SmsPermissionInfo : Screen
}
