package com.example.bingwahybrid.data.models

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class DrawerItem(val route: String, val title: String, val icon: ImageVector) {
    data object Home : DrawerItem("home", "Home", Icons.Outlined.Home)
    data object Offers : DrawerItem("offers", "Offers", Icons.Outlined.LocalOffer)
    data object Settings : DrawerItem("settings", "Settings", Icons.Outlined.Settings)
    data object Profile : DrawerItem("profile", "Profile", Icons.Outlined.Person)
}