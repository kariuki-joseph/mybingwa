package com.onebingwa.app.presentation.offers

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.presentation.components.AppTextField
import com.onebingwa.app.presentation.components.GlyphBadge
import com.onebingwa.app.presentation.components.GroupedDivider
import com.onebingwa.app.presentation.components.GroupedSurface
import com.onebingwa.app.presentation.components.ScreenTopBar

@Composable
fun OffersScreen(
    onBack: () -> Unit,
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
    var selectedCategory by remember { mutableStateOf(OfferCategory.ALL) }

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
        ScreenTopBar(title = "Offers", onBack = onBack)

        SegmentedControl(
            selectedIndex = selectedTab,
            options = listOf(
                SegmentOption("Mine", Icons.Filled.Inventory2),
                SegmentOption("Catalog", Icons.Filled.CloudDownload),
            ),
            onSelect = { selectedTab = it },
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
        )

        SegmentedControl(
            selectedIndex = selectedCategory.ordinal,
            options = OfferCategory.entries.map { SegmentOption(it.label) },
            onSelect = { selectedCategory = OfferCategory.entries[it] },
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
        )

        when (selectedTab) {
            0 -> MyOffersTab(
                offers = myOffers,
                category = selectedCategory,
                onEdit = viewModel::startEdit,
                onDelete = viewModel::requestDelete,
            )
            else -> SignatureOffersTab(
                items = signatureOffers,
                category = selectedCategory,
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

private enum class OfferCategory(val label: String) {
    ALL("All"),
    DATA("Data"),
    MINUTES("Minutes"),
    SMS("SMS"),
}

private fun OfferType.matches(category: OfferCategory): Boolean = when (category) {
    OfferCategory.ALL -> true
    OfferCategory.DATA -> this == OfferType.DATA
    OfferCategory.MINUTES -> this == OfferType.VOICE
    OfferCategory.SMS -> this == OfferType.SMS
}

private fun OfferType.sortIndex(): Int = when (this) {
    OfferType.DATA -> 0
    OfferType.VOICE -> 1
    OfferType.SMS -> 2
    OfferType.NONE -> 3
}

private data class SegmentOption(
    val label: String,
    val icon: ImageVector? = null,
)

@Composable
private fun SegmentedControl(
    selectedIndex: Int,
    options: List<SegmentOption>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    )
                    .clickable { onSelect(index) }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                option.icon?.let { icon ->
                    Icon(
                        imageVector = icon,
                        contentDescription = option.label,
                        tint = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun MyOffersTab(
    offers: List<Offer>,
    category: OfferCategory,
    onEdit: (Offer) -> Unit,
    onDelete: (Offer) -> Unit,
) {
    val visible = offers
        .filter { it.type.matches(category) }
        .sortedBy { it.type.sortIndex() }
    if (visible.isEmpty()) {
        EmptyState(
            icon = Icons.Outlined.LocalOffer,
            text = if (offers.isEmpty() || category == OfferCategory.ALL) {
                "No offers"
            } else {
                "No ${category.label} offers"
            },
        )
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        item {
            GroupedSurface {
                visible.forEachIndexed { index, offer ->
                    OfferCard(
                        title = offer.name,
                        price = "Ksh ${offer.price}",
                        type = offer.type,
                        actions = {
                            OfferIconAction(
                                icon = Icons.Outlined.Edit,
                                contentDescription = "Edit",
                                onClick = { onEdit(offer) },
                            )
                            OfferIconAction(
                                icon = Icons.Outlined.Delete,
                                contentDescription = "Delete",
                                tint = Color(0xFFC62828),
                                onClick = { onDelete(offer) },
                            )
                        },
                    )
                    if (index < visible.lastIndex) {
                        GroupedDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun SignatureOffersTab(
    items: List<SignatureOfferItem>,
    category: OfferCategory,
    isLoading: Boolean,
    downloadingIds: Set<String>,
    dryRunningIds: Set<String>,
    onDownload: (SignatureOfferItem) -> Unit,
    onDryRun: (SignatureOfferItem) -> Unit,
    onRefresh: () -> Unit,
) {
    val visible = items
        .filter { it.offer.type.matches(category) }
        .sortedBy { it.offer.type.sortIndex() }
    when {
        isLoading && items.isEmpty() -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
            }
        }
        items.isEmpty() -> {
            EmptyState(
                icon = Icons.Filled.CloudDownload,
                text = "Nothing here",
                actionIcon = Icons.Filled.Refresh,
                actionDescription = "Refresh",
                onAction = onRefresh,
            )
        }
        visible.isEmpty() -> {
            EmptyState(
                icon = Icons.Filled.CloudDownload,
                text = "No ${category.label} offers",
            )
        }
        else -> {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            ) {
                item {
                    GroupedSurface {
                        visible.forEachIndexed { index, item ->
                            val downloading = downloadingIds.contains(item.remoteId)
                            val dryRunning = dryRunningIds.contains(item.remoteId)
                            OfferCard(
                                title = item.offer.name,
                                price = "Ksh ${item.offer.price}",
                                type = item.offer.type,
                                actions = {
                                    if (item.isDownloaded) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Saved",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .padding(end = 4.dp)
                                                .size(18.dp),
                                        )
                                    }
                                    if (dryRunning) {
                                        CircularProgressIndicator(
                                            modifier = Modifier
                                                .padding(horizontal = 11.dp)
                                                .size(18.dp),
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        OfferIconAction(
                                            icon = Icons.Outlined.PlayCircle,
                                            contentDescription = "Try",
                                            onClick = { onDryRun(item) },
                                            enabled = !downloading,
                                        )
                                    }
                                    if (downloading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier
                                                .padding(horizontal = 11.dp)
                                                .size(18.dp),
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        OfferIconAction(
                                            icon = Icons.Outlined.Download,
                                            contentDescription = "Save",
                                            onClick = { onDownload(item) },
                                            enabled = !dryRunning,
                                        )
                                    }
                                },
                            )
                            if (index < visible.lastIndex) {
                                GroupedDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfferCard(
    title: String,
    price: String,
    type: OfferType,
    actions: @Composable () -> Unit,
) {
    val glyph = offerGlyph(type)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlyphBadge(icon = glyph.first, tint = glyph.second)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = price,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            actions()
        }
    }
}

@Composable
private fun OfferIconAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(40.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.35f),
            modifier = Modifier.size(22.dp),
        )
    }
}

private fun offerGlyph(type: OfferType): Pair<ImageVector, Color> {
    return when (type) {
        OfferType.DATA -> Icons.Filled.Wifi to Color(0xFF007AFF)
        OfferType.VOICE -> Icons.Filled.Call to Color(0xFF34C759)
        OfferType.SMS -> Icons.Filled.Sms to Color(0xFFAF52DE)
        OfferType.NONE -> Icons.Outlined.LocalOffer to Color(0xFFFF9500)
    }
}

@Composable
private fun EmptyState(
    icon: ImageVector,
    text: String,
    actionIcon: ImageVector? = null,
    actionDescription: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.size(48.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (actionIcon != null && onAction != null) {
            Spacer(modifier = Modifier.height(8.dp))
            IconButton(onClick = onAction) {
                Icon(
                    imageVector = actionIcon,
                    contentDescription = actionDescription,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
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
        title = { Text("Edit") },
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
        title = { Text(offerName) },
        text = {
            AppTextField(
                value = amountText,
                onValueChange = onAmountChange,
                label = "Price",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = amountText.isNotBlank(),
            ) {
                Text("Save")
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
        title = { Text("Replace?") },
        text = {
            Text(
                text = "$existingName · Ksh $amount",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            TextButton(onClick = onOverwrite) {
                Text("Replace")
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
    phoneText: String,
    onPhoneChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Try") },
        text = {
            AppTextField(
                value = phoneText,
                onValueChange = onPhoneChange,
                label = "Phone",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = phoneText.isNotBlank(),
            ) {
                Text("Start")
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
                Text("OK")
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
        title = { Text("Delete?") },
        text = {
            Text(
                text = offer.name,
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
