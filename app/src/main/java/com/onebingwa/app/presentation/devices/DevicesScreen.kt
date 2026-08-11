package com.onebingwa.app.presentation.devices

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.domain.utils.formatTimeAgo
import java.time.Instant

@Composable
fun DevicesScreen(
    viewModel: DevicesViewModel = hiltViewModel(),
) {
    val devices by viewModel.devices.collectAsState()
    val currentDeviceId by viewModel.currentDeviceId.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val message by viewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var editingDevice by remember { mutableStateOf<Device?>(null) }
    var deletingDevice by remember { mutableStateOf<Device?>(null) }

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
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        Text(
            text = "Devices",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Your claimed devices and their presence.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(20.dp))

        when {
            isLoading && devices.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
                }
            }

            devices.isEmpty() -> {
                Text(
                    text = "No devices yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(devices, key = { it.id }) { device ->
                        DeviceRow(
                            device = device,
                            isThisDevice = device.deviceId.equals(currentDeviceId, ignoreCase = true),
                            onEdit = { editingDevice = device },
                            onDelete = { deletingDevice = device },
                        )
                    }
                }
            }
        }

        SnackbarHost(hostState = snackbarHostState)
    }

    val deviceToEdit = editingDevice
    if (deviceToEdit != null) {
        RenameDeviceDialog(
            device = deviceToEdit,
            isSaving = isSaving,
            onDismiss = { editingDevice = null },
            onConfirm = { name ->
                viewModel.renameDevice(deviceToEdit.deviceId, name)
                editingDevice = null
            },
        )
    }

    val deviceToDelete = deletingDevice
    if (deviceToDelete != null) {
        val isThisDevice = deviceToDelete.deviceId.equals(currentDeviceId, ignoreCase = true)
        AlertDialog(
            onDismissRequest = { if (!isSaving) deletingDevice = null },
            title = { Text("Delete device?") },
            text = {
                Text(
                    if (isThisDevice) {
                        "“${deviceToDelete.name}” (${deviceToDelete.deviceId}) is this phone. " +
                            "Deleting it removes the claim; a new device id will be claimed next time."
                    } else {
                        "“${deviceToDelete.name}” (${deviceToDelete.deviceId}) will be permanently removed. " +
                            "This cannot be undone."
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteDevice(deviceToDelete.deviceId)
                        deletingDevice = null
                    },
                    enabled = !isSaving,
                ) {
                    Text(if (isSaving) "Deleting…" else "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingDevice = null }, enabled = !isSaving) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun DeviceRow(
    device: Device,
    isThisDevice: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val onlineColor = Color(0xFF00A651)
    val offlineColor = Color(0xFFC62828)
    val lastSeenText = formatLastSeen(device)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (device.isOnline) onlineColor else offlineColor),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = device.deviceId + if (isThisDevice) " · This device" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    Icons.Outlined.Edit,
                    contentDescription = "Rename",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (device.isOnline) "Online" else "Offline",
                style = MaterialTheme.typography.labelLarge,
                color = if (device.isOnline) onlineColor else offlineColor,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = lastSeenText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RenameDeviceDialog(
    device: Device,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var name by remember(device.deviceId) { mutableStateOf(device.name) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text("Rename device") },
        text = {
            Column {
                Text(
                    text = device.deviceId,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("Name") },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name) },
                enabled = !isSaving && name.trim().isNotEmpty(),
            ) {
                Text(if (isSaving) "Saving…" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Cancel")
            }
        },
    )
}

private fun formatLastSeen(device: Device): String {
    if (device.isOnline) return "Last seen: now"
    val iso = device.lastSeenIso ?: return "Last seen: never"
    val millis = runCatching { Instant.parse(iso).toEpochMilli() }.getOrNull()
        ?: return "Last seen: $iso"
    return "Last seen: ${formatTimeAgo(millis, System.currentTimeMillis())}"
}
