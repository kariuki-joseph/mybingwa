package com.example.bingwahybrid.ui.components

import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.example.bingwahybrid.data.models.DrawerItem

@Composable
fun AppDrawer(
    items: List<DrawerItem>,
    navController: NavHostController,
    closeDrawer: () -> Unit
) {
    ModalDrawerSheet {
        items.forEach { item ->
            NavigationDrawerItem(
                label = item.title,
                icon = item.icon,
                onClick = {
                    handleDrawerItemClick(item, navController, closeDrawer)
                }
            )
        }
    }
}

fun handleDrawerItemClick(
    drawerItem: DrawerItem,
    navController: NavHostController,
    closeDrawer: () -> Unit
) {
    when (drawerItem) {
        is DrawerItem.Home -> {
            navController.navigate("home") // Navigate to Home Screen
        }
        is DrawerItem.Offers -> {
            navController.navigate("offers") // Navigate to Offers Screen
        }
        is DrawerItem.Settings -> {
            navController.navigate("settings") // Navigate to Offers Screen
        }
        is DrawerItem.Profile -> {
            navController.navigate("profile") // Navigate to Profile Screen
        }

    }
    // Close the drawer after navigation
    closeDrawer()
}

