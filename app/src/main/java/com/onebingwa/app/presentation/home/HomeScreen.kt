package com.onebingwa.app.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.isFailed
import com.onebingwa.app.domain.enums.isSuccessful
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.utils.formatTimeAgo
import com.onebingwa.app.presentation.components.PrimaryButton
import com.onebingwa.app.presentation.components.SecondaryButton
import com.onebingwa.app.presentation.components.UserAvatar
import com.onebingwa.app.presentation.components.agentDisplayName
import com.onebingwa.app.presentation.components.agentInitials
import com.onebingwa.app.presentation.theme.Danger
import com.onebingwa.app.presentation.theme.StatusRunning
import com.onebingwa.app.presentation.theme.StatusStopped
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val agent by viewModel.agent.collectAsState()
    val airtimeBalance by viewModel.airtimeBalance.collectAsState()
    val isRefreshingBalance by viewModel.isRefreshingBalance.collectAsState()
    val centrifugoState by viewModel.centrifugoState.collectAsState()
    val liveTransactions by viewModel.liveTransactions.collectAsState()
    val isRetrying by viewModel.isRetrying.collectAsState()

    var selectedTransactionId by remember { mutableStateOf<UUID?>(null) }
    val selectedTransaction = liveTransactions.firstOrNull { it.id == selectedTransactionId }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(selectedTransactionId, selectedTransaction) {
        if (selectedTransactionId != null && selectedTransaction == null) {
            selectedTransactionId = null
        }
    }

    val firstName = agent?.firstName?.trim().orEmpty().ifBlank { "there" }
    val initials = agentInitials(agentDisplayName(agent?.firstName, agent?.lastName))
    val isOnline = centrifugoState == ConnectionState.CONNECTED

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UserAvatar(
                    initials = initials,
                    size = 40.dp,
                    online = isOnline,
                    onClick = onOpenProfile,
                )
                Text(
                    text = "Hi, $firstName",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(16.dp),
                    )
                    .padding(16.dp),
            ) {
                Text(
                    text = "AIRTIME",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatBalance(airtimeBalance),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(12.dp))
                SecondaryButton(
                    text = if (isRefreshingBalance) "Refreshing…" else "Refresh",
                    onClick = viewModel::refreshBalance,
                    loading = isRefreshingBalance,
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Live transactions",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "What the system is working on right now.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (liveTransactions.isEmpty()) {
            item {
                Text(
                    text = "No live transactions yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        } else {
            items(liveTransactions, key = { it.id }) { transaction ->
                LiveTransactionRow(
                    transaction = transaction,
                    onClick = { selectedTransactionId = transaction.id },
                )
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
}

@Composable
private fun LiveTransactionRow(
    transaction: Transaction,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = transaction.customer.name.ifBlank { "Unknown customer" },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = formatStatusLabel(transaction.status),
                style = MaterialTheme.typography.labelLarge,
                color = statusColor(transaction.status),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = transaction.offer?.name?.takeIf { it.isNotBlank() } ?: "No offer",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = formatTimeAgo(transaction.time, System.currentTimeMillis()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TransactionDetailSheet(
    transaction: Transaction,
    isRetrying: Boolean,
    onRetry: () -> Unit,
) {
    val response = transaction.responseMessage.trim().ifBlank {
        "No response yet."
    }
    val responseColor = statusColor(transaction.status)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            text = transaction.customer.name.ifBlank { "Unknown customer" },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = transaction.offer?.name?.takeIf { it.isNotBlank() } ?: "No offer",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = formatTimeAgo(transaction.time, System.currentTimeMillis()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = formatStatusLabel(transaction.status),
                style = MaterialTheme.typography.labelLarge,
                color = responseColor,
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Response",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = response,
            style = MaterialTheme.typography.bodyLarge,
            color = responseColor,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(responseColor.copy(alpha = 0.08f))
                .padding(14.dp),
        )

        if (transaction.status.isFailed()) {
            Spacer(modifier = Modifier.height(20.dp))
            PrimaryButton(
                text = if (isRetrying) "Retrying…" else "Retry",
                onClick = onRetry,
                loading = isRetrying,
            )
        }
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

private fun formatStatusLabel(status: TransactionStatus): String {
    return status.name
        .lowercase()
        .split('_')
        .joinToString(" ") { part ->
            part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
}

@Composable
private fun statusColor(status: TransactionStatus): Color {
    return when {
        status.isSuccessful() -> StatusRunning
        status.isFailed() -> Danger
        status == TransactionStatus.PROCESSING -> MaterialTheme.colorScheme.primary
        else -> StatusStopped
    }
}
