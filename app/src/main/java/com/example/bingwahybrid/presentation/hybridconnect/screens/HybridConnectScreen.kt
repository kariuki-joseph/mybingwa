package com.example.bingwahybrid.presentation.hybridconnect.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Share
import androidx.compose.foundation.clickable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.devices.model.LinkedDevice
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.hybridconnect.viewmodel.HybridConnectViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HybridConnectScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: HybridConnectViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val isLoading by viewModel.isLoading.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val connectId by viewModel.connectId.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val connectionStatusProgress by viewModel.connectionStatusProgress.collectAsState()
    val linkedDevices by viewModel.linkedDevices.collectAsState()
    var showLinkedDevicesBottomSheet by remember { mutableStateOf(false) }
    var deviceToDelete by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirmationDialog by remember { mutableStateOf(false) }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetErrorMessage()
        }
    }

    LaunchedEffect(successMessage) {
        successMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSuccessMessage()
        }
    }


    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Hybrid Connect") },
            navigationIcon = {
                IconButton(onClick = {
                    navController.popBackStack()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )
    }) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            HybridConnectScreenContent(
                connectId = connectId,
                isLoading = isLoading,
                isGenerating = isGenerating,
                connectionStatusProgress = connectionStatusProgress,
                onGenerateConnectId = { viewModel.generateConnectId() },
                onOnlineStatusToggle = { prevStatus -> viewModel.toggleConnectionStatus(prevStatus) },
                isOnline = isOnline,
                linkedDevices = linkedDevices,
                onLinkedDevicesClick = { showLinkedDevicesBottomSheet = true }
            )
        }
    }


    if (showLinkedDevicesBottomSheet) {
        LinkedDevicesBottomSheet(
            devices = linkedDevices,
            deviceConnectionStates = viewModel.deviceConnectionStates.collectAsState().value,
            onDismiss = { showLinkedDevicesBottomSheet = false },
            onDelete = { deviceId ->
                deviceToDelete = deviceId
                showDeleteConfirmationDialog = true
            }
        )
    }

    if (showDeleteConfirmationDialog && deviceToDelete != null) {
        DeleteLinkedDeviceConfirmationDialog(
            deviceName = linkedDevices.find { it.deviceId == deviceToDelete }?.deviceName ?: "device",
            onConfirm = {
                viewModel.deleteLinkedDevice(deviceToDelete!!)
                deviceToDelete = null
                showDeleteConfirmationDialog = false
                if (linkedDevices.size <= 1) {
                    showLinkedDevicesBottomSheet = false
                }
            },
            onDismiss = {
                showDeleteConfirmationDialog = false
                deviceToDelete = null
            }
        )
    }
}

@Composable
fun HybridConnectScreenContent(
    modifier: Modifier = Modifier,
    connectId: String? = null,
    isLoading: Boolean = false,
    isGenerating: Boolean = false,
    connectionStatusProgress: Boolean = false,
    onGenerateConnectId: () -> Unit,
    onOnlineStatusToggle: (prevStatus: Boolean) -> Unit,
    isOnline: Boolean = false,
    linkedDevices: List<LinkedDevice> = emptyList(),
    onLinkedDevicesClick: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }

    Box(
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 4.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isOnline) "Connected" else "Disconnected",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.width(4.dp))
            Dot(
                color = if (isOnline) Color.Green else MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier.size(40.dp)
            ) {
                if (connectionStatusProgress) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .scale(.6f)
                            .align(Alignment.Center)
                    )
                } else {
                    Switch(
                        enabled = connectId != null,
                        checked = isOnline,
                        onCheckedChange = { onOnlineStatusToggle(isOnline) },
                        modifier = Modifier
                            .scale(.8f)
                            .align(Alignment.Center),
                    )
                }
            }
        }
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            if (connectId != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 50.dp),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = "Your Connect ID",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.ExtraLight,
                        ),
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 50.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isLoading) {
                        CircularProgressIndicator()
                    } else {
                        Text(
                            text = connectId,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = {
                                val id = connectId.split("-")[1]
                                clipboardManager.setText(AnnotatedString(id))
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
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(
                            onClick = {
                                openCustomShareSheet(context, connectId)
                            }
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share")
                        }
                    }
                }
            }

            if (connectId == null) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Connect multiple devices with Hybrid Connect. For best performance, make sure this device is connected to WiFI or WiFI Hotspot.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Spacer(modifier = Modifier.height(64.dp))
                CustomButton(
                    onClick = onGenerateConnectId,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator()
                    } else {
                        Text(
                            "Generate Connect ID",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        if (linkedDevices.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Linked Devices",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.clickable { onLinkedDevicesClick() }
                )
            }
        }
    }
}

private fun openCustomShareSheet(context: Context, connectId: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, connectId)
    }

    val clipboardIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, connectId)
        putExtra(Intent.EXTRA_TITLE, "Copy to Clipboard")
    }

    val chooserIntent = Intent.createChooser(shareIntent, "Share via")
    chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(clipboardIntent))

    context.startActivity(chooserIntent)
}

@Composable
private fun Dot(
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(color, CircleShape)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LinkedDevicesBottomSheet(
    devices: List<LinkedDevice>,
    deviceConnectionStates: Map<String, ConnectionState>,
    onDismiss: () -> Unit,
    onDelete: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = if (devices.size == 1) {
                    "Linked Device"
                } else {
                    "Linked Devices"
                },
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
            )

            Text(
                text = "Tap a device to unlink",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            devices.forEachIndexed { index, device ->
                val connectionState =
                    deviceConnectionStates[device.deviceId] ?: ConnectionState.Disconnected
                val (statusText, statusColor) = when (connectionState) {
                    is ConnectionState.Connected -> "Connected" to MaterialTheme.colorScheme.primary
                    is ConnectionState.Connecting -> "Connecting..." to MaterialTheme.colorScheme.primary
                    is ConnectionState.Reconnecting -> "Reconnecting..." to MaterialTheme.colorScheme.primary
                    is ConnectionState.FatalError -> "Disconnected" to MaterialTheme.colorScheme.error
                    is ConnectionState.Disconnected -> "Disconnected" to MaterialTheme.colorScheme.error
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            scope.launch {
                                sheetState.hide()
                            }
                            onDelete(device.deviceId)
                        }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = "Device Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(36.dp)
                            .padding(end = 12.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = device.deviceName,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Dot(
                                color = statusColor,
                                modifier = Modifier.size(8.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = statusColor
                            )
                        }
                    }
                }
                if (index < devices.size - 1) {
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun DeleteLinkedDeviceConfirmationDialog(
    deviceName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Delete Linked Device")
        },
        text = {
            Text("Are you sure you want to delete \"$deviceName\"? You can always add it back by scanning its QR code")
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text(
                    text = "Delete",
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun HybridConnectScreenPreview() {
    HybridConnectScreenContent(
        connectId = "BHC-2224",
        isLoading = false,
        isOnline = true,
        connectionStatusProgress = false,
        onGenerateConnectId = {},
        onOnlineStatusToggle = {},
        linkedDevices = listOf(
            LinkedDevice(
                deviceId = "server-123",
                fcmToken = null,
                deviceName = "Pixel 8 Pro",
                url = "ws://example.com"
            )
        ),
        onLinkedDevicesClick = {}
    )
}