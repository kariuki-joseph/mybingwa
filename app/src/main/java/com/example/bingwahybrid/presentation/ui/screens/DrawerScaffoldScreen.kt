package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.example.bingwahybrid.presentation.ui.components.AppDrawer
import com.example.bingwahybrid.presentation.ui.components.CustomTopAppBar
import com.example.bingwahybrid.presentation.navigation.DrawerItem
import kotlinx.coroutines.launch

@Composable
fun DrawerScaffoldScreen(
    navController: NavHostController,
    topBarTitle: String,
    content: @Composable () -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val items = listOf(
        DrawerItem.Home,
        DrawerItem.Offers,
        DrawerItem.Settings,
        DrawerItem.Profile
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                items = items,
                navController = navController,
                closeDrawer = {
                    scope.launch {
                        drawerState.close()
                    }
                }
            )
        },
        content = {
            Scaffold(
                topBar = {
                    CustomTopAppBar(
                        topBarTitle = topBarTitle,
                        onMenuClick = { scope.launch { drawerState.open() } }
                    )
                },
                content = { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        content()
                    }
                }
            )
        }
    )
}
