package com.onebingwa.app.presentation.navigation

sealed class Route(val path: String) {
    data object Splash : Route("splash")
    data object Login : Route("login")
    data object Register : Route("register")
    data object Main : Route("main")
    data object Home : Route("home")
    data object Offers : Route("offers")
    data object Devices : Route("devices")
    data object ApiKeys : Route("api_keys")
    data object Settings : Route("settings")
    data object Profile : Route("profile")
    data object AccessibilityInfo : Route("accessibility_info")
}
