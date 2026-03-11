package com.example.bingwahybrid.presentation.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.sms.model.AuthorizedSender
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.viewmodel.AuthorizedSendersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthorizedSendersScreen(
    modifier: Modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    navController: NavHostController,
    viewModel: AuthorizedSendersViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val authorizedSenders by viewModel.authorizedSenders.collectAsState()
    val isAddDialogVisible by viewModel.isAddDialogVisible.collectAsState()
    val phoneNumber by viewModel.phoneNumber.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Authorized Senders") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.showAddDialog() }) {
                Icon(Icons.Default.Add, contentDescription = "Add Sender")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            if (authorizedSenders.isEmpty()) {
                EmptyState()
            } else {
                AuthorizedSendersList(
                    senders = authorizedSenders,
                    onDeleteSender = viewModel::deleteAuthorizedSender
                )
            }

            if (isAddDialogVisible) {
                AddSenderDialog(
                    phoneNumber = phoneNumber,
                    onPhoneNumberChange = viewModel::updatePhoneNumber,
                    onDismiss = viewModel::hideAddDialog,
                    onConfirm = viewModel::addAuthorizedSender
                )
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No authorized senders yet",
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "Add senders using the + button",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AuthorizedSendersList(
    senders: List<AuthorizedSender>,
    onDeleteSender: (AuthorizedSender) -> Unit,
) {
    LazyColumn {
        items(
            items = senders,
            key = { it.id }
        ) { sender ->
            SenderItem(
                sender = sender,
                onDelete = { onDeleteSender(sender) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        item {
            Spacer(modifier = Modifier.height(80.dp)) // FAB spacing
        }
    }
}

@Composable
private fun SenderItem(
    sender: AuthorizedSender,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.Message,
                    contentDescription = "Message",
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = sender.sender,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun AddSenderDialog(
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val isValidNumber = phoneNumber.length == 10 && phoneNumber.all { it.isDigit() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Add Authorized Sender")
        },
        text = {
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { input ->
                    if (input.length <= 10 && input.all { it.isDigit() }) {
                        onPhoneNumberChange(input)
                    }
                },
                label = { Text("Phone Number") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        keyboardController?.hide()
                        if (isValidNumber) onConfirm()
                    }
                ),
                supportingText = {
                    Text(
                        text = "${phoneNumber.length}/10",
                    )
                },
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = isValidNumber
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}