package com.onebingwa.app.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.presentation.components.AppTextField
import com.onebingwa.app.presentation.components.GlyphBadge
import com.onebingwa.app.presentation.components.GroupedDivider
import com.onebingwa.app.presentation.components.GroupedSurface
import com.onebingwa.app.presentation.components.ScreenTopBar
import com.onebingwa.app.presentation.components.UserAvatar
import com.onebingwa.app.presentation.components.agentDisplayName
import com.onebingwa.app.presentation.components.agentInitials

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val agent by viewModel.agent.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val currentDevice by viewModel.currentDevice.collectAsState()
    val isLoggingOut by viewModel.isLoggingOut.collectAsState()
    val isSavingDevice by viewModel.isSavingDevice.collectAsState()
    val message by viewModel.message.collectAsState()
    val loggedOut by viewModel.loggedOut.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showRenameDialog by remember { mutableStateOf(false) }

    LaunchedEffect(loggedOut) {
        if (loggedOut) onLoggedOut()
    }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessage()
        }
    }

    val displayName = agentDisplayName(agent?.firstName, agent?.lastName)
    val initials = agentInitials(displayName)
    val deviceName = currentDevice?.name?.trim().orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenTopBar(title = "Profile", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            UserAvatar(initials = initials, size = 80.dp, online = isOnline)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = displayName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        GroupedSurface(modifier = Modifier.padding(horizontal = 16.dp)) {
            ProfileRow(
                icon = Icons.Filled.Phone,
                tint = Color(0xFF34C759),
                value = agent?.phoneNumber.orEmpty().ifBlank { "—" },
                showDivider = true,
            )
            ProfileRow(
                icon = Icons.Filled.Email,
                tint = Color(0xFF007AFF),
                value = agent?.email.orEmpty().ifBlank { "—" },
                showDivider = deviceName.isNotEmpty(),
            )
            if (deviceName.isNotEmpty() && currentDevice != null) {
                ProfileRow(
                    icon = Icons.Filled.Smartphone,
                    tint = Color(0xFF00A651),
                    value = deviceName,
                    caption = "This device",
                    trailingChevron = true,
                    onClick = { showRenameDialog = true },
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        GroupedSurface(modifier = Modifier.padding(horizontal = 16.dp)) {
            ProfileRow(
                icon = Icons.AutoMirrored.Filled.Logout,
                tint = Color(0xFFFF3B30),
                value = if (isLoggingOut) "…" else "Log Out",
                valueColor = Color(0xFFFF3B30),
                onClick = if (isLoggingOut) null else viewModel::logout,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        SnackbarHost(hostState = snackbarHostState)
    }

    val deviceToRename = currentDevice
    if (showRenameDialog && deviceToRename != null) {
        RenameDeviceDialog(
            device = deviceToRename,
            isSaving = isSavingDevice,
            onDismiss = { showRenameDialog = false },
            onConfirm = { name ->
                viewModel.renameCurrentDevice(name)
                showRenameDialog = false
            },
        )
    }
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    tint: Color,
    value: String,
    showDivider: Boolean = false,
    trailingChevron: Boolean = false,
    caption: String? = null,
    valueColor: Color = MaterialTheme.colorScheme.onBackground,
    onClick: (() -> Unit)? = null,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlyphBadge(icon = icon, tint = tint)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = valueColor,
                )
                if (caption != null) {
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (trailingChevron) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        if (showDivider) {
            GroupedDivider()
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
        title = { Text("Name") },
        text = {
            AppTextField(
                value = name,
                onValueChange = { name = it },
                label = "Name",
                enabled = !isSaving,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name) },
                enabled = !isSaving && name.trim().isNotEmpty(),
            ) {
                Text(if (isSaving) "…" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Cancel")
            }
        },
    )
}
