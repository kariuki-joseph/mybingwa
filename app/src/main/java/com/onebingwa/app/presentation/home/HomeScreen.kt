package com.onebingwa.app.presentation.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.isFailed
import com.onebingwa.app.domain.enums.isSuccessful
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.utils.formatTimeAgo
import com.onebingwa.app.presentation.components.GlyphBadge
import com.onebingwa.app.presentation.components.GroupedDivider
import com.onebingwa.app.presentation.components.GroupedSurface
import com.onebingwa.app.presentation.components.SectionLabel
import com.onebingwa.app.presentation.components.UserAvatar
import com.onebingwa.app.presentation.components.agentDisplayName
import com.onebingwa.app.presentation.components.agentInitials
import com.onebingwa.app.presentation.theme.Danger
import com.onebingwa.app.presentation.theme.StatusRunning
import com.onebingwa.app.presentation.theme.StatusStopped
import java.util.Calendar
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val agent by viewModel.agent.collectAsState()
    val appState by viewModel.appState.collectAsState()
    val airtimeBalance by viewModel.airtimeBalance.collectAsState()
    val isRefreshingBalance by viewModel.isRefreshingBalance.collectAsState()
    val centrifugoState by viewModel.centrifugoState.collectAsState()
    val liveTransactions by viewModel.liveTransactions.collectAsState()
    val isRetrying by viewModel.isRetrying.collectAsState()
    val isDeleting by viewModel.isDeleting.collectAsState()

    var selectedTransactionId by remember { mutableStateOf<UUID?>(null) }
    var armedDeleteId by remember { mutableStateOf<UUID?>(null) }
    var pendingDelete by remember { mutableStateOf<Transaction?>(null) }
    val selectedTransaction = liveTransactions.firstOrNull { it.id == selectedTransactionId }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(selectedTransactionId, selectedTransaction) {
        if (selectedTransactionId != null && selectedTransaction == null) {
            selectedTransactionId = null
        }
    }

    LaunchedEffect(armedDeleteId, liveTransactions) {
        if (armedDeleteId != null && liveTransactions.none { it.id == armedDeleteId }) {
            armedDeleteId = null
        }
    }

    val firstName = agent?.firstName?.trim().orEmpty()
    val initials = agentInitials(agentDisplayName(agent?.firstName, agent?.lastName))
    val isOnline = centrifugoState == ConnectionState.CONNECTED
    val salutation = greetingSalutation()
    val sectionTitle = if (appState == AppState.STATE_RUNNING) "Running" else "Live"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UserAvatar(
                    initials = initials,
                    size = 48.dp,
                    online = isOnline,
                    onClick = onOpenProfile,
                    contentDescription = "Profile",
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (firstName.isBlank()) salutation else "$salutation,",
                        style = if (firstName.isBlank()) {
                            MaterialTheme.typography.titleLarge
                        } else {
                            MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal)
                        },
                        color = if (firstName.isBlank()) {
                            MaterialTheme.colorScheme.onBackground
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                    )
                    if (firstName.isNotBlank()) {
                        Text(
                            text = firstName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            GroupedSurface {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlyphBadge(
                        icon = Icons.Filled.AccountBalanceWallet,
                        tint = Color(0xFF00A651),
                        size = 36.dp,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                    ) {
                        Text(
                            text = "Airtime",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = formatBalance(airtimeBalance),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isRefreshingBalance) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            IconButton(onClick = viewModel::refreshBalance) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Refresh",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }

        item {
            SectionLabel(text = sectionTitle)
        }

        if (liveTransactions.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "None",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            item {
                GroupedSurface {
                    liveTransactions.forEachIndexed { index, transaction ->
                        LiveTransactionRow(
                            transaction = transaction,
                            deleteArmed = armedDeleteId == transaction.id,
                            onClick = {
                                armedDeleteId = null
                                selectedTransactionId = transaction.id
                            },
                            onLongClick = { armedDeleteId = transaction.id },
                            onDelete = {
                                pendingDelete = transaction
                            },
                        )
                        if (index < liveTransactions.lastIndex) {
                            GroupedDivider()
                        }
                    }
                }
            }
        }
    }

    if (selectedTransaction != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedTransactionId = null },
            sheetState = sheetState,
        ) {
            TransactionDetailSheet(
                transaction = selectedTransaction,
                isRetrying = isRetrying,
                onRetry = {
                    viewModel.retryTransaction(selectedTransaction)
                },
            )
        }
    }

    pendingDelete?.let { transaction ->
        AlertDialog(
            onDismissRequest = { if (!isDeleting) pendingDelete = null },
            title = { Text("Delete?") },
            text = {
                Text(
                    text = transaction.customer.name.ifBlank { "Customer" },
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTransaction(transaction)
                        pendingDelete = null
                        armedDeleteId = null
                        if (selectedTransactionId == transaction.id) {
                            selectedTransactionId = null
                        }
                    },
                    enabled = !isDeleting,
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDelete = null },
                    enabled = !isDeleting,
                ) {
                    Text("Cancel")
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LiveTransactionRow(
    transaction: Transaction,
    deleteArmed: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val status = statusVisual(transaction.status)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlyphBadge(icon = status.icon, tint = status.color)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
        ) {
            Text(
                text = transaction.customer.name.ifBlank { "Customer" },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val offerName = transaction.offer?.name?.takeIf { it.isNotBlank() }
            if (offerName != null) {
                Text(
                    text = offerName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (deleteArmed) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete",
                    tint = Danger,
                    modifier = Modifier.size(22.dp),
                )
            }
        } else {
            Text(
                text = formatTimeAgo(transaction.time, System.currentTimeMillis()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TransactionDetailSheet(
    transaction: Transaction,
    isRetrying: Boolean,
    onRetry: () -> Unit,
) {
    val response = transaction.responseMessage.trim().ifBlank { "—" }
    val status = statusVisual(transaction.status)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlyphBadge(icon = status.icon, tint = status.color, size = 36.dp)
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = transaction.customer.name.ifBlank { "Customer" },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = transaction.offer?.name?.takeIf { it.isNotBlank() } ?: status.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = formatTimeAgo(transaction.time, System.currentTimeMillis()),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = response,
            style = MaterialTheme.typography.bodyLarge,
            color = status.color,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(status.color.copy(alpha = 0.08f))
                .padding(14.dp),
        )

        if (transaction.status.isFailed()) {
            Spacer(modifier = Modifier.height(16.dp))
            IconButton(
                onClick = onRetry,
                enabled = !isRetrying,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                if (isRetrying) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Replay,
                        contentDescription = "Retry",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }
    }
}

private data class StatusVisual(
    val label: String,
    val icon: ImageVector,
    val color: Color,
)

private fun statusVisual(status: TransactionStatus): StatusVisual {
    return when {
        status.isSuccessful() -> StatusVisual("Done", Icons.Filled.CheckCircle, StatusRunning)
        status.isFailed() -> StatusVisual("Failed", Icons.Filled.Error, Danger)
        status == TransactionStatus.PROCESSING -> StatusVisual(
            "Live",
            Icons.Filled.HourglassTop,
            StatusRunning,
        )
        status == TransactionStatus.RESCHEDULED -> StatusVisual(
            "Later",
            Icons.Filled.Schedule,
            StatusStopped,
        )
        else -> StatusVisual("Wait", Icons.Filled.HourglassTop, StatusStopped)
    }
}

private fun greetingSalutation(hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): String {
    return when (hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }
}

private fun formatBalance(raw: String): String {
    val value = raw.trim()
    if (value.isEmpty() || value == "—") return "—"
    return if (value.startsWith("Ksh", ignoreCase = true) || value.startsWith("KES", ignoreCase = true)) {
        value
    } else {
        "Ksh $value"
    }
}
