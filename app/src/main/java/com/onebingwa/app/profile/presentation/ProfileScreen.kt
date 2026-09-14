package com.onebingwa.app.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.onebingwa.app.home.components.GroupedSurface
import com.onebingwa.app.home.components.ScreenTopBar
import com.onebingwa.app.home.components.SectionLabel
import com.onebingwa.app.home.components.UserAvatar
import com.onebingwa.app.home.components.agentInitials
import com.onebingwa.app.shell.theme.Danger
import com.onebingwa.app.worker.domain.GroupSubscription

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val isOnline by viewModel.isOnline.collectAsState()
    val currentDevice by viewModel.currentDevice.collectAsState()
    val memberships by viewModel.memberships.collectAsState()
    val leavingNamespace by viewModel.leavingNamespace.collectAsState()
    val message by viewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingLeave by remember { mutableStateOf<GroupSubscription?>(null) }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessage()
        }
    }

    val device = currentDevice
    val deviceName = device?.name?.trim().orEmpty()
    val deviceId = device?.deviceId.orEmpty()
    val initials = agentInitials(
        deviceName.replace('-', ' ').ifBlank { deviceId.replace('-', ' ') }.ifBlank { "OB" },
    )
    val isLeaving = leavingNamespace != null
    val pendingName = pendingLeave?.displayName().orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
    ) {
        ScreenTopBar(title = "Device", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            UserAvatar(initials = initials, size = 80.dp, online = isOnline)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = deviceName.ifBlank { if (device == null) "Not joined" else deviceId },
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (deviceId.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = deviceId,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        SectionLabel(text = "Device Groups")
        if (memberships.isEmpty()) {
            GroupedSurface(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "No groups yet. Scan a join QR to add one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                )
            }
        } else {
            // Wrap content when short; scroll when tall. Cap so the list can't blow the screen.
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .weight(1f, fill = false)
                    .heightIn(max = 420.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .verticalScroll(rememberScrollState()),
            ) {
                memberships.forEachIndexed { index, membership ->
                    if (index > 0) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        )
                    }
                    DeviceGroupRow(
                        membership = membership,
                        leaving = leavingNamespace == membership.namespace,
                        enabled = !isLeaving,
                        onLeave = { pendingLeave = membership },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        SnackbarHost(hostState = snackbarHostState)
    }

    pendingLeave?.let { membership ->
        val leavingThis = leavingNamespace == membership.namespace
        AlertDialog(
            onDismissRequest = { if (!isLeaving) pendingLeave = null },
            title = {
                Text(if (membership.isConnect()) "Disconnect this phone?" else "Leave this cluster?")
            },
            text = {
                Text(
                    if (memberships.size > 1) {
                        "Leave $pendingName? This device stays in the other groups. Only this group's settings are removed."
                    } else {
                        "Leave $pendingName? This device will stop receiving work until you scan a new join QR."
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.leaveGroup(membership.namespace) },
                    enabled = !isLeaving,
                ) {
                    if (leavingThis) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Danger,
                        )
                    } else {
                        Text("Leave", color = Danger)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingLeave = null },
                    enabled = !isLeaving,
                ) {
                    Text("Cancel")
                }
            },
        )
    }

    LaunchedEffect(leavingNamespace, memberships) {
        val pending = pendingLeave ?: return@LaunchedEffect
        if (leavingNamespace == null && memberships.none { it.namespace == pending.namespace }) {
            pendingLeave = null
        }
    }
}

@Composable
private fun DeviceGroupRow(
    membership: GroupSubscription,
    leaving: Boolean,
    enabled: Boolean,
    onLeave: () -> Unit,
) {
    val description = membership.description.trim()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Groups,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp),
        ) {
            Text(
                text = membership.displayName(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (description.isNotEmpty()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        TextButton(
            onClick = onLeave,
            enabled = enabled && !leaving,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        ) {
            if (leaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = Danger,
                )
            } else {
                Text(if (membership.isConnect()) "Disconnect" else "Leave cluster", color = Danger)
            }
        }
    }
}

private fun GroupSubscription.displayName(): String =
    groupName.trim().ifBlank { "Device group" }
