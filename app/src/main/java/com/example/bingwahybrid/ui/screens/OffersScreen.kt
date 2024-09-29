package com.example.bingwahybrid.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.ui.components.NavigationDrawerItem
import com.example.bingwahybrid.ui.components.OfferItem
import com.example.bingwahybrid.ui.components.OfferScreenAppBar
import com.example.bingwahybrid.ui.components.OfferScreenFilterChips
import kotlinx.coroutines.launch

@Composable
fun OffersScreen(
    offers: List<Offer>,
    onAllClick: () -> Unit,
    onDataClick: () -> Unit,
    onAirtimeClick: () -> Unit,
    onEditClick: (Offer) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val items = listOf(
        NavigationDrawerItem("Home", Icons.Filled.Home),
        NavigationDrawerItem("Offers", Icons.Filled.LocalOffer),
        NavigationDrawerItem("Profile", Icons.Filled.Person),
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
                    OfferScreenAppBar(onAddClick = onAddClick)
                },
                content = { innerPadding ->
                    Column(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(vertical = 1.dp, horizontal = 8.dp)
                    ) {
                        OfferScreenFilterChips(
                            onAllClick = onAllClick,
                            onDataClick = onDataClick,
                            onAirtimeClick = onAirtimeClick
                        )
                        LazyColumn(
                            modifier = modifier.padding(8.dp)
                        ) {
                            items(offers) { offer ->
                                OfferItem(
                                    offer = offer,
                                    onEditClick = { onEditClick(offer) }
                                )
                            }
                        }
                    }
                }
            )
        }
    )
}

@Preview(showBackground = true)
@Composable
fun OffersScreenPreview() {
    val sampleOffers = listOf(
        Offer(id = 1, name = "1.5GB for 3hrs", price = 100, ussdCode = "*123*1#", validity = "30 days"),
        Offer(id = 2, name = "500MB for 1hr", price = 50, ussdCode = "*123*2#", validity = "7 days"),
        Offer(id = 3, name = "2GB for 24hrs", price = 200, ussdCode = "*123*3#", validity = "1 day"),
        Offer(id = 4, name = "5GB for 7 days", price = 500, ussdCode = "*123*4#", validity = "7 days"),
        Offer(id = 5, name = "10GB for 30 days", price = 1000, ussdCode = "*123*5#", validity = "30 days"),
        Offer(id = 6, name = "20GB for 30 days", price = 2000, ussdCode = "*123*6#", validity = "30 days"),
    )

    OffersScreen(
        offers = sampleOffers,
        onAllClick = { /* Preview action */ },
        onDataClick = { /* Preview action */ },
        onAirtimeClick = { /* Preview action */ },
        onEditClick = { /* Preview action */ },
        onAddClick = { /* Preview action */ }
    )
}