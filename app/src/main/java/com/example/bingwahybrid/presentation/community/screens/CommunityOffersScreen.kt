package com.example.bingwahybrid.presentation.community.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.features.enums.FeatureCodes
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.model.OfferVerificationInfo
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.community.components.CommunityOfferItem
import com.example.bingwahybrid.presentation.community.components.DownloadOfferDialog
import com.example.bingwahybrid.presentation.community.components.HakikishaSubscriptionCounterRow
import com.example.bingwahybrid.presentation.community.viewmodel.CommunityOffersViewModel
import com.example.bingwahybrid.presentation.community.viewmodel.HakikishaOfferWithStatus
import com.example.bingwahybrid.presentation.navigation.Route
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityOffersScreen(
    navController: NavHostController,
    viewModel: CommunityOffersViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val loadingState by viewModel.loadingState.collectAsState()
    val hakikishaOffers by viewModel.hakikishaOffers.collectAsState()
    val downloadingOfferIds by viewModel.downloadingOfferIds.collectAsState()
    val snackBarMessage by viewModel.snackBarMessage.collectAsState()
    val downloadOfferDialogData by viewModel.showDownloadOfferDialog.collectAsState()
    val hakikishaRemainingMs by viewModel.hakikishaRemainingMs.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(snackBarMessage) {
        snackBarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackBarMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Community Offers") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(selectedTabIndex = selectedTabIndex) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Hakikisha Offers") }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Community Offers") }
                )
            }

            when (selectedTabIndex) {
                0 -> {
                    HakikishaOffersContent(
                        loadingState = loadingState,
                        offers = hakikishaOffers,
                        downloadingOfferIds = downloadingOfferIds,
                        hakikishaRemainingMs = hakikishaRemainingMs,
                        onCounterClick = {
                            navController.navigate(
                                "${Route.MySubscription.name}/${FeatureCodes.SUBSCRIPTION_HAKIKISHA_OFFERS}"
                            )
                        },
                        onDownloadClick = { offer, verificationInfo ->
                            viewModel.downloadOffer(offer, verificationInfo)
                        },
                        onOfferClick = { featureCode ->
                            navController.navigate("${Route.MySubscription.name}/$featureCode")
                        }
                    )
                }

                1 -> {
                    CommunityOffersContent()
                }
            }
        }
    }

    DownloadOfferDialog(
        showDialog = downloadOfferDialogData != null,
        defaultPrice = downloadOfferDialogData?.selectedPrice ?: 0,
        hasExistingOfferAtPrice = downloadOfferDialogData?.existingOfferAtPrice != null,
        onConfirm = { price -> viewModel.confirmDownloadOffer(price) },
        onConfirmReplace = { viewModel.confirmReplaceAtSelectedPrice() },
        onEditPrice = { viewModel.editSelectedPrice() },
        onDismiss = { viewModel.cancelDownloadOfferDialog() }
    )
}

@Composable
fun HakikishaOffersContent(
    loadingState: LoadingState,
    offers: List<HakikishaOfferWithStatus>,
    downloadingOfferIds: Set<UUID>,
    hakikishaRemainingMs: Long,
    onCounterClick: () -> Unit,
    onDownloadClick: (Offer, OfferVerificationInfo) -> Unit,
    onOfferClick: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        HakikishaSubscriptionCounterRow(
            remainingMs = hakikishaRemainingMs,
            onCounterClick = onCounterClick,
        )

        when {
            loadingState == LoadingState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            offers.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = "Empty Offers",
                            modifier = Modifier.padding(bottom = 16.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        )
                        Text(
                            text = "No Hakikisha offers available",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            ),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                ) {
                    items(offers) { offerWithStatus ->
                        CommunityOfferItem(
                            offer = offerWithStatus.offer,
                            isDownloading = downloadingOfferIds.contains(offerWithStatus.offer.id),
                            isLocked = offerWithStatus.isLocked,
                            requiresPurchase = offerWithStatus.requiresPurchase,
                            onDownloadClick = {
                                onDownloadClick(offerWithStatus.offer, offerWithStatus.verificationInfo)
                            },
                            onItemClick = if (offerWithStatus.requiresPurchase) {
                                { onOfferClick(offerWithStatus.verificationInfo.code) }
                            } else {
                                null
                            },
                            onNavigateToSubscription = if (
                                offerWithStatus.requiresPurchase && offerWithStatus.isLocked
                            ) {
                                { onOfferClick(offerWithStatus.verificationInfo.code) }
                            } else {
                                null
                            },
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CommunityOffersContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Inbox,
                contentDescription = "Empty Community Offers",
                modifier = Modifier.padding(bottom = 16.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
            )
            Text(
                text = "No Community Offers at the moment",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                ),
                textAlign = TextAlign.Center,
            )
        }
    }
}
