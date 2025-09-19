package com.example.bingwahybrid.presentation.sitelink.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.presentation.sitelink.screens.components.LocalOfferItem
import com.example.bingwahybrid.presentation.sitelink.viewmodel.AddSiteLinkOfferViewModel
import com.example.bingwahybrid.presentation.offers.components.OfferScreenFilterChips

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSiteLinkOfferScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: AddSiteLinkOfferViewModel = hiltViewModel(),
) {
    val offers by viewModel.filteredOffers.collectAsState()
    val selectedOfferType by viewModel.selectedOfferType.collectAsState()
    val loadingStates by viewModel.loadingStates.collectAsState()
    val isSiteLinkLoading by viewModel.isSiteLinkLoading.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadOnlineOffers()
    }

    Column {
        TopAppBar(
            title = {
                Text(
                    "Add SiteLink Offers"
                )
            },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            })

        OfferScreenFilterChips(
            onOfferTypeSelected = { offerType -> viewModel.onOfferTypeSelected(offerType) },
            selectedOfferType = selectedOfferType
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (offers.isEmpty()) {
            EmptyOffersState(
                selectedOfferType = selectedOfferType,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (isSiteLinkLoading) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(modifier = Modifier.fillMaxSize()) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else {
                    items(offers) { offer ->
                        LocalOfferItem(
                            offer = offer,
                            isAddingToSiteLink = loadingStates[offer.id] == true,
                            onAddToSiteLink = {
                                viewModel.addOfferToSiteLink(it)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    item {
                        Spacer(modifier = Modifier.height(84.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyOffersState(
    selectedOfferType: OfferType,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Icon(
            imageVector = Icons.Default.Inbox,
            contentDescription = "Empty Offers",
            modifier = Modifier
                .size(64.dp)
                .padding(bottom = 16.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        )
        Text(
            text = when (selectedOfferType) {
                OfferType.NONE -> "All offers have been added to SiteLink"
                OfferType.DATA -> "All data offers have been added to SiteLink"
                OfferType.VOICE -> "All Minutes offers have been added to SiteLink"
                OfferType.SMS -> "All SMS offers have been added to SiteLink"
            },
            style = MaterialTheme.typography.titleMedium.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        )
    }
}