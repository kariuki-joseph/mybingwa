package com.example.bingwahybrid.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.services.TransactionService
import com.example.bingwahybrid.ui.components.*
import com.example.bingwahybrid.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel
) {
    val transactions = viewModel.transactions.collectAsState().value
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val items = listOf(
        NavigationDrawerItem("Home", Icons.Filled.Home),
        NavigationDrawerItem("Offers", Icons.Filled.LocalOffer),
        NavigationDrawerItem("Profile", Icons.Filled.Person)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                items.forEach { item ->
                    NavigationDrawerItem(
                        label = item.label,
                        icon = item.icon,
                        onClick = {
                            scope.launch {
                                drawerState.close()
                            }
                        }
                    )
                }
            }
        },
        content = {
            Scaffold(
                topBar = {
                    CustomTopAppBar(
                        onMenuClick = { scope.launch { drawerState.open() } }
                    )
                },
                content = { innerPadding ->
                    Column(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(vertical = 1.dp, horizontal = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                        ) {
                            StatisticsBox(label = "Transactions", value = "86")
                            StatisticsBox(label = "Airtime Balance", value = "10,000")
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            FilterChips(viewModel = viewModel)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        TransactionList(transactions = transactions)
                    }
                }
            )
        }
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewHomeScreen() {
    HomeScreen(viewModel = HomeViewModel(TransactionRepository(TransactionService())))
}