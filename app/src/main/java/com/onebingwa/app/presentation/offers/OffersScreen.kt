package com.onebingwa.app.presentation.offers

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.onebingwa.app.domain.offers.model.Offer
import com.onebingwa.app.presentation.components.AppTextField
import com.onebingwa.app.presentation.theme.SafaricomGreenSoft

@Composable
fun OffersScreen(
    viewModel: OffersViewModel = hiltViewModel(),
) {
    val myOffers by viewModel.myOffers.collectAsState()
    val signatureOffers by viewModel.signatureOffers.collectAsState()
    val isLoadingSignature by viewModel.isLoadingSignature.collectAsState()
    val downloadingIds by viewModel.downloadingIds.collectAsState()
    val message by viewModel.message.collectAsState()
    val editingOffer by viewModel.editingOffer.collectAsState()
    val isSavingEdit by viewModel.isSavingEdit.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 1) viewModel.loadSignatureOffers()
    }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Text(
            text = "Offers",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("My Offers") },
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Signature Offers") },
            )
        }

        when (selectedTab) {
            0 -> MyOffersTab(
                offers = myOffers,
                onEdit = viewModel::startEdit,
            )
            else -> SignatureOffersTab(
                items = signatureOffers,
                isLoading = isLoadingSignature,
                downloadingIds = downloadingIds,
                onDownload = viewModel::downloadOffer,
                onRefresh = viewModel::loadSignatureOffers,
            )
        }

        SnackbarHost(hostState = snackbarHostState)
    }

    editingOffer?.let { offer ->
        EditOfferDialog(
            offer = offer,
            saving = isSavingEdit,
            onDismiss = viewModel::dismissEdit,
            onSave = viewModel::saveEdit,
        )
    }
}

@Composable
private fun MyOffersTab(
    offers: List<Offer>,
    onEdit: (Offer) -> Unit,
) {
    if (offers.isEmpty()) {
        EmptyState("No offers yet. Download from Signature Offers.")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(offers, key = { it.id }) { offer ->
            OfferCard(
                title = offer.name,
                subtitle = "${offer.ussdCode} · ${offer.type.name}",
                price = "Ksh ${offer.price}",
                trailing = {
                    IconButton(onClick = { onEdit(offer) }) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun SignatureOffersTab(
    items: List<SignatureOfferItem>,
    isLoading: Boolean,
    downloadingIds: Set<String>,
    onDownload: (SignatureOfferItem) -> Unit,
    onRefresh: () -> Unit,
) {
    when {
        isLoading && items.isEmpty() -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        items.isEmpty() -> {
            EmptyState(
                text = "No Signature Offers found.",
                actionLabel = "Refresh",
                onAction = onRefresh,
            )
        }
        else -> {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(items, key = { it.remoteId }) { item ->
                    val downloading = downloadingIds.contains(item.remoteId)
                    OfferCard(
                        title = item.offer.name,
                        subtitle = "${item.offer.ussdCode} · ${item.offer.type.name}",
                        price = "Ksh ${item.offer.price}",
                        trailing = {
                            when {
                                item.isDownloaded -> {
                                    Text(
                                        text = "Saved",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(end = 8.dp),
                                    )
                                }
                                downloading -> {
                                    CircularProgressIndicator(
                                        modifier = Modifier
                                            .padding(end = 12.dp)
                                            .size(22.dp),
                                        strokeWidth = 2.dp,
                                    )
                                }
                                else -> {
                                    IconButton(onClick = { onDownload(item) }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Download,
                                            contentDescription = "Download",
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun OfferCard(
    title: String,
    subtitle: String,
    price: String,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = price,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(SafaricomGreenSoft)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        trailing()
    }
}

@Composable
private fun EmptyState(
    text: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun EditOfferDialog(
    offer: Offer,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, price: String) -> Unit,
) {
    var name by remember(offer.id) { mutableStateOf(offer.name) }
    var price by remember(offer.id) { mutableStateOf(offer.price.toString()) }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Edit offer") },
        text = {
            Column {
                AppTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Name",
                    enabled = !saving,
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = price,
                    onValueChange = { price = it.filter { ch -> ch.isDigit() } },
                    label = "Price",
                    enabled = !saving,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name, price) },
                enabled = !saving,
            ) {
                if (saving) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) {
                Text("Cancel")
            }
        },
    )
}
