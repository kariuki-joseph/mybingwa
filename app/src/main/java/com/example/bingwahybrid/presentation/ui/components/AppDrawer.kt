package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.layout.width
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.bingwahybrid.presentation.navigation.DrawerItem
import com.example.bingwahybrid.presentation.navigation.Route

@Composable
fun AppDrawer(
    items: List<DrawerItem>,
    navController: NavHostController,
    closeDrawer: () -> Unit,
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    ModalDrawerSheet(
        modifier = Modifier.width(screenWidth/1.5f),
    ) {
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
    closeDrawer: () -> Unit,
) {
    when (drawerItem) {
        is DrawerItem.Home -> {
            navController.navigate(Route.Home.name)
        }

        is DrawerItem.Offers -> {
            navController.navigate(Route.Offers.name)
        }

        is DrawerItem.Settings -> {
            navController.navigate(Route.Settings.name)
        }

        is DrawerItem.Profile -> {
            navController.navigate(Route.Profile.name)
        }

    }
    // Close the drawer after navigation
    closeDrawer()
}

