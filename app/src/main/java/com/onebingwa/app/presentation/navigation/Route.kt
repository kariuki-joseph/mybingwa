package com.onebingwa.app.presentation.navigation

sealed class Route(val path: String) {
    data object Splash : Route("splash")
    data object Login : Route("login")
    data object Register : Route("register")
    data object Main : Route("main")
    data object Profile : Route("profile")
    data object ScanJoin : Route("scan_join")
    data object AccessibilityInfo : Route("accessibility_info")
}
