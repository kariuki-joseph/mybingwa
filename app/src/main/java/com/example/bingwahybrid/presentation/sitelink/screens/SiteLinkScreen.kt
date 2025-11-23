package com.example.bingwahybrid.presentation.sitelink.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.devices.model.Device
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.sitelink.enums.SiteLinkAccountType
import com.example.bingwahybrid.domain.sitelink.model.SiteLink
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.sitelink.screens.components.SiteLinkOfferItem
import com.example.bingwahybrid.presentation.sitelink.viewmodel.SiteLinkViewModel
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteLinkScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: SiteLinkViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val siteLink by viewModel.mySiteLink.collectAsState()
    val offers by viewModel.offers.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isSiteLinkActive by viewModel.isSiteLinkActive.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSiteLinkLoading by viewModel.isSiteLinkLoading.collectAsState()
    val loadingStates by viewModel.loadingStates.collectAsState()
    val availableDevices by viewModel.availableDevices.collectAsState()
    val offerDevices by viewModel.offerDevices.collectAsState()
    val deviceSelectionLoadingStates by viewModel.deviceSelectionLoadingStates.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadAllSiteLinkData()
    }

    LaunchedEffect(successMessage) {
        successMessage?.let {
            SnackbarManager.showMessage(scope, it)
            delay(2000)
            viewModel.resetSnackbarMessage()
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            SnackbarManager.showMessage(scope, it)
            delay(2000)
            viewModel.resetSnackbarMessage()
        }
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("SiteLink") }, navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        })
    }) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            if (isSiteLinkLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                if (siteLink == null) {
                    Text(
                        text = "Let your customers easily buy offers online with BingwaHybrid SiteLink, including purchases for other numbers.",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    CustomButton(
                        primary = false,
                        modifier = Modifier.align(Alignment.End),
                        onClick = {
                            navController.navigate(Route.CreateSiteLink.name)
                        },
                    ) {
                        Text("Get Started")
                    }
                }

                siteLink?.let { siteLink ->
                    SiteLinkScreenContent(
                        siteLink = siteLink,
                        isSiteLinkActive = isSiteLinkActive,
                        onSiteLinkActiveStatusChanged = {
                            viewModel.onSiteLinkActiveStatusChanged(
                                it
                            )
                        },
                        offers = offers,
                        isLoading = isLoading,
                        loadingStates = loadingStates,
                        deviceSelectionLoadingStates = deviceSelectionLoadingStates,
                        availableDevices = availableDevices,
                        offerDevices = offerDevices,
                        onDeleteSiteLinkOffer = { offer ->
                            viewModel.removeSiteLinkOffer(offer)
                        },
                        onAddSiteLinkOffers = {
                            navController.navigate(Route.AddSiteLinkOffer.name)
                        },
                        onEditSiteLink = { navController.navigate(Route.EditSiteLink.name) },
                        onRelayDeviceChanged = { offerId, device ->
                            viewModel.updateOfferRelayDevice(offerId, device)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SiteLinkScreenContent(
    siteLink: SiteLink,
    offers: List<Offer>,
    isSiteLinkActive: Boolean,
    isLoading: Boolean = false,
    loadingStates: Map<UUID, Boolean> = emptyMap(),
    deviceSelectionLoadingStates: Map<UUID, Boolean> = emptyMap(),
    availableDevices: List<Device> = emptyList(),
    offerDevices: Map<UUID, Device?> = emptyMap(),
    onSiteLinkActiveStatusChanged: (Boolean) -> Unit,
    onDeleteSiteLinkOffer: (Offer) -> Unit,
    onAddSiteLinkOffers: () -> Unit = {},
    onRelayDeviceChanged: (offerId: UUID, device: Device?) -> Unit = { _, _ -> },
    onEditSiteLink: (siteLink: SiteLink) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }

    Column {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.small
                    )
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = siteLink.siteName,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        TextButton(
                            onClick = { onEditSiteLink(siteLink) }
                        ) {
                            Text(
                                text = "Edit",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = siteLink.url,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.primary,
                                textDecoration = TextDecoration.Underline
                            ),
                            modifier = Modifier.clickable { openInBrowser(context, siteLink.url) }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            modifier = Modifier
                                .padding(start = 5.dp)
                                .size(24.dp),
                            onClick = {
                                clipboardManager.setText(AnnotatedString(siteLink.url))
                                isCopied = true
                                scope.launch {
                                    delay(2000)
                                    isCopied = false
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isCopied) Icons.Filled.Check else Icons.Default.ContentCopy,
                                contentDescription = if (isCopied) "Copied" else "Copy",
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(onClick = { openCustomShareSheet(context, siteLink.url) }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(
                            onClick = { openInBrowser(context, siteLink.url) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                contentDescription = "Open in Browser",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Activate",
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .weight(1f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Box(modifier = Modifier.size(40.dp)) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.Center)
                        )
                    } else {
                        Switch(
                            checked = isSiteLinkActive,
                            onCheckedChange = { onSiteLinkActiveStatusChanged(it) },
                            modifier = Modifier
                                .scale(.8f)
                                .align(Alignment.Center)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SiteLink Offers",
                style = MaterialTheme.typography.titleMedium,
            )
            TextButton(
                onClick = onAddSiteLinkOffers
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Offers")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
            if (offers.isEmpty()) {
                item {
                    SiteLinkOffersEmptyState(
                        onAddSiteLinkOffers = onAddSiteLinkOffers
                    )
                }
            } else {
                items(offers) { offer ->
                    SiteLinkOfferItem(
                        offer = offer,
                        device = offerDevices[offer.id],
                        availableDevices = availableDevices,
                        isLoading = loadingStates[offer.id] ?: false,
                        isDeviceSelectionLoading = deviceSelectionLoadingStates,
                        onDeleteSiteLinkOffer = onDeleteSiteLinkOffer,
                        onDeviceSelected = { onRelayDeviceChanged(offer.id, it) }
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

private fun openCustomShareSheet(context: Context, link: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, link)
    }

    val clipboardIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, link)
        putExtra(Intent.EXTRA_TITLE, "Copy to Clipboard")
    }

    val chooserIntent = Intent.createChooser(shareIntent, "Share via")
    chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(clipboardIntent))

    context.startActivity(chooserIntent)
}

fun openInBrowser(context: Context, link: String) {
    val browserIntent = Intent(Intent.ACTION_VIEW, link.toUri())
    context.startActivity(browserIntent)
}

@Composable
private fun SiteLinkOffersEmptyState(
    modifier: Modifier = Modifier,
    onAddSiteLinkOffers: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp)
            .then(modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "You do not have any SiteLink offers yet.",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        )

        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = onAddSiteLinkOffers,
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Offers")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SiteLinkScreenPreview() {
    val siteLink = SiteLink(
        id = "2ab3cd4f",
        siteName = "Mwirigi Enterprises",
        url = "https://bingwahybrid.com/Mwirigi",
        accountType = SiteLinkAccountType.MPESA,
        accountNumber = "1287"
    )
    SiteLinkScreenContent(
        siteLink = siteLink,
        offers = emptyList(),
        isSiteLinkActive = false,
        onSiteLinkActiveStatusChanged = { },
        onDeleteSiteLinkOffer = { },
        onEditSiteLink = { }
    )
}