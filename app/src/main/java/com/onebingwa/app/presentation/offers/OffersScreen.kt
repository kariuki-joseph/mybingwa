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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Color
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
import com.onebingwa.app.offers.domain.model.Offer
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
    val dryRunningIds by viewModel.dryRunningIds.collectAsState()
    val message by viewModel.message.collectAsState()
    val editingOffer by viewModel.editingOffer.collectAsState()
    val isSavingEdit by viewModel.isSavingEdit.collectAsState()
    val downloadPrompt by viewModel.downloadPrompt.collectAsState()
    val dryRunPrompt by viewModel.dryRunPrompt.collectAsState()
    val dryRunResult by viewModel.dryRunResult.collectAsState()
    val offerPendingDelete by viewModel.offerPendingDelete.collectAsState()
    val isDeleting by viewModel.isDeleting.collectAsState()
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
                onDelete = viewModel::requestDelete,
            )
            else -> SignatureOffersTab(
                items = signatureOffers,
                isLoading = isLoadingSignature,
                downloadingIds = downloadingIds,
                dryRunningIds = dryRunningIds,
                onDownload = viewModel::requestDownload,
                onDryRun = viewModel::requestDryRun,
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

    downloadPrompt?.let { prompt ->
        if (prompt.existingOffer != null) {
            OverwriteOfferDialog(
                amount = prompt.amountText,
                existingName = prompt.existingOffer.name,
                onDismiss = viewModel::dismissDownloadPrompt,
                onOverwrite = viewModel::confirmDownloadOverwrite,
            )
        } else {
            DownloadAmountDialog(
                offerName = prompt.item.offer.name,
                amountText = prompt.amountText,
                onAmountChange = viewModel::updateDownloadAmount,
                onDismiss = viewModel::dismissDownloadPrompt,
                onConfirm = viewModel::confirmDownloadAmount,
            )
        }
    }

    dryRunPrompt?.let { prompt ->
        DryRunPhoneDialog(
            offerName = prompt.item.offer.name,
            phoneText = prompt.phoneText,
            onPhoneChange = viewModel::updateDryRunPhone,
            onDismiss = viewModel::dismissDryRunPrompt,
            onConfirm = viewModel::confirmDryRun,
        )
    }

    dryRunResult?.let { result ->
        DryRunResultDialog(
            result = result,
            onDismiss = viewModel::dismissDryRunResult,
        )
    }

    offerPendingDelete?.let { offer ->
        DeleteOfferDialog(
            offer = offer,
            deleting = isDeleting,
            onDismiss = viewModel::dismissDeletePrompt,
            onConfirm = viewModel::confirmDelete,
        )
    }
}

@Composable
private fun MyOffersTab(
    offers: List<Offer>,
    onEdit: (Offer) -> Unit,
    onDelete: (Offer) -> Unit,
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onEdit(offer) }) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(onClick = { onDelete(offer) }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete",
                                tint = Color(0xFFC62828),
                            )
                        }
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
    dryRunningIds: Set<String>,
    onDownload: (SignatureOfferItem) -> Unit,
    onDryRun: (SignatureOfferItem) -> Unit,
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
                    val dryRunning = dryRunningIds.contains(item.remoteId)
                    OfferCard(
                        title = item.offer.name,
                        subtitle = "${item.offer.ussdCode} · code ${item.verification.code}",
                        price = "Ksh ${item.offer.price}",
                        trailing = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (item.isDownloaded) {
                                    Text(
                                        text = "Saved",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(end = 4.dp),
                                    )
                                }
                                if (dryRunning) {
                                    CircularProgressIndicator(
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .size(22.dp),
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    IconButton(
                                        onClick = { onDryRun(item) },
                                        enabled = !downloading,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.PlayArrow,
                                            contentDescription = "Dry run",
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                                if (downloading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .size(22.dp),
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    IconButton(
                                        onClick = { onDownload(item) },
                                        enabled = !dryRunning,
                                    ) {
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

@Composable
private fun DownloadAmountDialog(
    offerName: String,
    amountText: String,
    onAmountChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Download offer") },
        text = {
            Column {
                Text(
                    text = offerName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = amountText,
                    onValueChange = onAmountChange,
                    label = "Sell amount (Ksh)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = amountText.isNotBlank(),
            ) {
                Text("Continue")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun OverwriteOfferDialog(
    amount: String,
    existingName: String,
    onDismiss: () -> Unit,
    onOverwrite: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Offer already exists") },
        text = {
            Text(
                text = "“$existingName” is already saved at Ksh $amount. Overwrite it, or cancel and pick a different amount.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            TextButton(onClick = onOverwrite) {
                Text("Overwrite")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun DryRunPhoneDialog(
    offerName: String,
    phoneText: String,
    onPhoneChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dry run") },
        text = {
            Column {
                Text(
                    text = "Runs $offerName in Advanced mode and skips the last confirm step.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = phoneText,
                    onValueChange = onPhoneChange,
                    label = "Phone number",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = phoneText.isNotBlank(),
            ) {
                Text("Start dry run")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun DryRunResultDialog(
    result: DryRunResultUi,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = result.title,
                color = if (result.success) {
                    Color(0xFF00A651)
                } else {
                    Color(0xFFC62828)
                },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = result.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

@Composable
private fun DeleteOfferDialog(
    offer: Offer,
    deleting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!deleting) onDismiss() },
        title = { Text("Delete offer") },
        text = {
            Text(
                text = "Remove “${offer.name}” (Ksh ${offer.price}) from My Offers?",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = !deleting,
            ) {
                if (deleting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !deleting) {
                Text("Cancel")
            }
        },
    )
}
