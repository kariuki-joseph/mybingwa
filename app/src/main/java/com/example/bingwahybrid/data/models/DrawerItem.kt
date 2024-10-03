package com.example.bingwahybrid.data.models

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class DrawerItem(val route: String, val title: String, val icon: ImageVector) {
    data object Home : DrawerItem("home", "Home", Icons.Filled.Home)
    data object Offers : DrawerItem("offers", "Offers", Icons.Filled.LocalOffer)
    data object Settings : DrawerItem("settings", "Settings", Icons.Filled.LocalOffer)
    data object Profile : DrawerItem("profile", "Profile", Icons.Filled.Person)
}