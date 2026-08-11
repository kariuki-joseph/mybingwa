package com.onebingwa.app.presentation.apikeys

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.onebingwa.app.apikeys.domain.model.ApiKey
import com.onebingwa.app.apikeys.domain.model.ApiKeyScopes
import com.onebingwa.app.apikeys.domain.model.CreatedApiKey
import com.onebingwa.app.domain.utils.formatTimeAgo
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun ApiKeysScreen(
    viewModel: ApiKeysViewModel = hiltViewModel(),
) {
    val keys by viewModel.keys.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val message by viewModel.message.collectAsState()
    val newlyCreatedKey by viewModel.newlyCreatedKey.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingKey by remember { mutableStateOf<ApiKey?>(null) }
    var revokingKey by remember { mutableStateOf<ApiKey?>(null) }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessage()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            Text(
                text = "API Keys",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Create and manage keys for Connect and other integrations.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(20.dp))

            when {
                isLoading && keys.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
                    }
                }

                keys.isEmpty() -> {
                    Text(
                        text = "No API keys yet. Tap + to create one.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(keys, key = { it.id }) { apiKey ->
                            ApiKeyRow(
                                apiKey = apiKey,
                                onEdit = { editingKey = apiKey },
                                onRevoke = { revokingKey = apiKey },
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Create API key")
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
        )
    }

    if (showCreateDialog) {
        ApiKeyFormDialog(
            title = "Create API key",
            confirmLabel = if (isSaving) "Creating…" else "Create",
            initialName = "",
            initialScopes = listOf(ApiKeyScopes.TRANSACTIONS_WRITE),
            isSaving = isSaving,
            onDismiss = { if (!isSaving) showCreateDialog = false },
            onConfirm = { name, scopes ->
                viewModel.createKey(name, scopes)
                showCreateDialog = false
            },
        )
    }

    val keyToEdit = editingKey
    if (keyToEdit != null) {
        ApiKeyFormDialog(
            title = "Edit API key",
            confirmLabel = if (isSaving) "Saving…" else "Save",
            initialName = keyToEdit.name,
            initialScopes = keyToEdit.scopes,
            isSaving = isSaving,
            onDismiss = { if (!isSaving) editingKey = null },
            onConfirm = { name, scopes ->
                viewModel.updateKey(keyToEdit.id, name, scopes)
                editingKey = null
            },
        )
    }

    val keyToRevoke = revokingKey
    if (keyToRevoke != null) {
        AlertDialog(
            onDismissRequest = { if (!isSaving) revokingKey = null },
            title = { Text("Revoke API key?") },
            text = {
                Text(
                    "“${keyToRevoke.name}” (${keyToRevoke.keyPrefix}…) will stop working immediately. " +
                        "This cannot be undone.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.revokeKey(keyToRevoke.id)
                        revokingKey = null
                    },
                    enabled = !isSaving,
                ) {
                    Text(if (isSaving) "Revoking…" else "Revoke")
                }
            },
            dismissButton = {
                TextButton(onClick = { revokingKey = null }, enabled = !isSaving) {
                    Text("Cancel")
                }
            },
        )
    }

    val created = newlyCreatedKey
    if (created != null) {
        CreatedKeyDialog(
            created = created,
            onCopy = {
                copyToClipboard(context, created.key)
            },
            onDismiss = { viewModel.clearNewlyCreatedKey() },
        )
    }
}

@Composable
private fun ApiKeyRow(
    apiKey: ApiKey,
    onEdit: () -> Unit,
    onRevoke: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = apiKey.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = apiKey.keyPrefix,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = FontFamily.Monospace,
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    Icons.Outlined.Edit,
                    contentDescription = "Edit",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = onRevoke) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = "Revoke",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Scopes: ${apiKey.scopes.joinToString { ApiKeyScopes.label(it) }}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Last used: ${formatOptionalInstant(apiKey.lastUsedAt, neverLabel = "never")}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Expires: ${formatExpiry(apiKey.expiresAt)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ApiKeyFormDialog(
    title: String,
    confirmLabel: String,
    initialName: String,
    initialScopes: List<String>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (name: String, scopes: List<String>) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedScopes by remember {
        mutableStateOf(initialScopes.ifEmpty { listOf(ApiKeyScopes.TRANSACTIONS_WRITE) }.toSet())
    }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("Name") },
                    placeholder = { Text("Connect webhook") },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Scopes",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                ApiKeyScopes.all.forEach { scope ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSaving) {
                                selectedScopes = if (scope in selectedScopes) {
                                    selectedScopes - scope
                                } else {
                                    selectedScopes + scope
                                }
                            }
                            .padding(vertical = 4.dp),
                    ) {
                        Checkbox(
                            checked = scope in selectedScopes,
                            onCheckedChange = { checked ->
                                selectedScopes = if (checked) {
                                    selectedScopes + scope
                                } else {
                                    selectedScopes - scope
                                }
                            },
                            enabled = !isSaving,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = ApiKeyScopes.label(scope),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, selectedScopes.toList()) },
                enabled = !isSaving && name.trim().isNotEmpty() && selectedScopes.isNotEmpty(),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun CreatedKeyDialog(
    created: CreatedApiKey,
    onCopy: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save your API key") },
        text = {
            Column {
                Text(
                    text = "This is the only time the full key is shown. Copy and store it securely.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = created.apiKey.name,
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(12.dp),
                ) {
                    Text(
                        text = created.key,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onCopy) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy key")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
        dismissButton = {
            TextButton(onClick = onCopy) {
                Text("Copy")
            }
        },
    )
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("API key", text))
}

private fun formatOptionalInstant(iso: String?, neverLabel: String): String {
    if (iso.isNullOrBlank()) return neverLabel
    val millis = runCatching { Instant.parse(iso).toEpochMilli() }.getOrNull()
        ?: return iso
    return formatTimeAgo(millis, System.currentTimeMillis())
}

private fun formatExpiry(iso: String?): String {
    if (iso.isNullOrBlank()) return "never"
    val instant = runCatching { Instant.parse(iso) }.getOrNull() ?: return iso
    val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        .withZone(ZoneId.systemDefault())
    return formatter.format(instant)
}
