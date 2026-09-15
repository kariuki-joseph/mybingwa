package com.onebingwa.app.home.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.isFailed
import com.onebingwa.app.domain.enums.isSuccessful
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.utils.PermissionHelper
import com.onebingwa.app.domain.utils.formatTimeAgo
import com.onebingwa.app.home.components.AccessibilityAttentionRow
import com.onebingwa.app.home.components.ChoosePreferredSim
import com.onebingwa.app.home.components.GlyphBadge
import com.onebingwa.app.home.components.GroupedDivider
import com.onebingwa.app.home.components.GroupedSurface
import com.onebingwa.app.home.components.OverlayPermissionAttentionRow
import com.onebingwa.app.home.components.PhonePermissionAttentionRow
import com.onebingwa.app.home.components.SmsPermissionAttentionRow
import com.onebingwa.app.home.components.UserAvatar
import com.onebingwa.app.home.components.agentInitials
import com.onebingwa.app.home.viewmodels.HomeViewModel
import com.onebingwa.app.home.viewmodels.PreferredSimViewModel
import com.onebingwa.app.overlay.infrastructure.FloatingBubbleService
import com.onebingwa.app.shell.theme.Danger
import com.onebingwa.app.shell.theme.StatusRunning
import com.onebingwa.app.shell.theme.StatusStopped
import com.onebingwa.app.transactions.domain.model.Transaction
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onOpenProfile: () -> Unit,
    onOpenScanJoin: () -> Unit,
    onOpenAccessibilityGuide: () -> Unit,
    onOpenSmsPermissionGuide: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    preferredSimViewModel: PreferredSimViewModel = hiltViewModel(),
) {
    val currentDevice by viewModel.currentDevice.collectAsState()
    val centrifugoState by viewModel.centrifugoState.collectAsState()
    val liveTransactions by viewModel.liveTransactions.collectAsState()
    val isRetrying by viewModel.isRetrying.collectAsState()
    val isAccessibilityEnabled by viewModel.isAccessibilityEnabled.collectAsState()
    val requiresSmsSend by viewModel.requiresSmsSend.collectAsState()
    val requiresRunUssd by viewModel.requiresRunUssd.collectAsState()
    val appState by viewModel.appState.collectAsState()
    val preferredSimPrompt by preferredSimViewModel.prompt.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val hasJoinedGroup = currentDevice != null

    var hasSmsSendPermission by remember {
        mutableStateOf(PermissionHelper.hasSmsSendPermission(context))
    }
    var hasUssdPermissions by remember {
        mutableStateOf(PermissionHelper.hasUssdDialPermissions(context))
    }
    var hasOverlayPermission by remember {
        mutableStateOf(PermissionHelper.canDrawOverlays(context))
    }
    var didAutoRequestUssdPermissions by rememberSaveable { mutableStateOf(false) }

    fun refreshSmsPermission() {
        hasSmsSendPermission = PermissionHelper.hasSmsSendPermission(context)
    }

    fun refreshUssdPermissions() {
        hasUssdPermissions = PermissionHelper.hasUssdDialPermissions(context)
    }

    fun refreshOverlayPermission() {
        hasOverlayPermission = PermissionHelper.canDrawOverlays(context)
        if (hasOverlayPermission && appState == AppState.STATE_RUNNING) {
            FloatingBubbleService.start(context)
        }
    }

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasSmsSendPermission = granted
        if (!granted && requiresSmsSend) {
            val activity = PermissionHelper.findActivity(context)
            // Silent deny / don't-ask-again after this attempt → settings guide only.
            if (activity != null && PermissionHelper.cannotShowSmsPermissionDialog(activity)) {
                onOpenSmsPermissionGuide()
            }
        }
    }

    val ussdPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        refreshUssdPermissions()
        if (hasUssdPermissions) return@rememberLauncherForActivityResult
        val activity = PermissionHelper.findActivity(context) ?: return@rememberLauncherForActivityResult
        if (PermissionHelper.cannotShowUssdPermissionDialog(activity)) {
            PermissionHelper.openApplicationDetailsSettings(activity)
        }
    }

    fun requestUssdPermissions() {
        if (!requiresRunUssd) return
        refreshUssdPermissions()
        if (hasUssdPermissions) return

        val activity = PermissionHelper.findActivity(context)
        if (activity != null && PermissionHelper.cannotShowUssdPermissionDialog(activity)) {
            PermissionHelper.openApplicationDetailsSettings(activity)
            return
        }

        PermissionHelper.markUssdPermissionsRequested(context)
        ussdPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.CALL_PHONE,
                Manifest.permission.READ_PHONE_STATE,
            ),
        )
    }

    fun onSmsAttentionClick() {
        // Only when a joined group needs send_messages.
        if (!requiresSmsSend) return
        refreshSmsPermission()
        if (hasSmsSendPermission) return

        val activity = PermissionHelper.findActivity(context)
        if (activity != null && PermissionHelper.cannotShowSmsPermissionDialog(activity)) {
            onOpenSmsPermissionGuide()
            return
        }

        // First ask or rationale available → system permission dialog.
        PermissionHelper.markSmsSendPermissionRequested(context)
        smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
    }

    var selectedTransactionId by remember { mutableStateOf<UUID?>(null) }
    var armedDeleteId by remember { mutableStateOf<UUID?>(null) }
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

    LaunchedEffect(hasJoinedGroup) {
        preferredSimViewModel.refresh(hasJoinedGroup)
    }

    LaunchedEffect(requiresRunUssd, hasUssdPermissions) {
        if (!requiresRunUssd || hasUssdPermissions || didAutoRequestUssdPermissions) return@LaunchedEffect
        didAutoRequestUssdPermissions = true
        requestUssdPermissions()
    }

    DisposableEffect(lifecycleOwner, hasJoinedGroup) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshAccessibilityStatus()
                preferredSimViewModel.refresh(hasJoinedGroup)
                refreshSmsPermission()
                refreshUssdPermissions()
                refreshOverlayPermission()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val deviceName = currentDevice?.name?.trim().orEmpty()
    val deviceId = currentDevice?.deviceId.orEmpty()
    val initials = agentInitials(
        deviceName.replace('-', ' ').ifBlank { deviceId.replace('-', ' ') }.ifBlank { "OB" },
    )
    val isOnline = centrifugoState == ConnectionState.CONNECTED

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Sticky top chrome: device row through scan QR — stays pinned while the list scrolls.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 16.dp)
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UserAvatar(
                initials = initials,
                size = 48.dp,
                online = isOnline,
                onClick = onOpenProfile,
                contentDescription = "Device",
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = deviceName.ifBlank { if (currentDevice == null) "Not joined" else deviceId },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = when {
                        currentDevice == null -> "Scan a group QR to join"
                        deviceId.isNotBlank() -> deviceId
                        else -> "Device"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onOpenScanJoin) {
                Icon(
                    imageVector = Icons.Filled.QrCodeScanner,
                    contentDescription = "Scan join QR",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            // Extra bottom inset so the last rows can scroll clear of the centered power FAB.
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 108.dp),
        ) {
            preferredSimPrompt?.let { prompt ->
                item {
                    ChoosePreferredSim(
                        prompt = prompt,
                        onSelect = preferredSimViewModel::confirm,
                    )
                }
            }

            if (!hasOverlayPermission) {
                item {
                    GroupedSurface {
                        OverlayPermissionAttentionRow(
                            onClick = { PermissionHelper.openOverlayPermissionSettings(context) },
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            if (requiresRunUssd && !isAccessibilityEnabled) {
                item {
                    GroupedSurface {
                        AccessibilityAttentionRow(onClick = onOpenAccessibilityGuide)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            if (requiresRunUssd && !hasUssdPermissions) {
                item {
                    GroupedSurface {
                        PhonePermissionAttentionRow(onClick = { requestUssdPermissions() })
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            if (requiresSmsSend && !hasSmsSendPermission) {
                item {
                    GroupedSurface {
                        SmsPermissionAttentionRow(onClick = { onSmsAttentionClick() })
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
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
                                onDelete = {},
                            )
                            if (index < liveTransactions.lastIndex) {
                                GroupedDivider()
                            }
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
                text = transaction.namespace.ifBlank { "Transaction" },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val offerLabel = transaction.offer?.ussdCode?.takeIf { it.isNotBlank() }
            if (offerLabel != null) {
                Text(
                    text = offerLabel,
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
                    text = transaction.namespace.ifBlank { "Transaction" },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = transaction.offer?.ussdCode?.takeIf { it.isNotBlank() } ?: status.label,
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
