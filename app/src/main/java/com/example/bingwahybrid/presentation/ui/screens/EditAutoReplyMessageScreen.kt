package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.model.AutoReplyPlaceHolder
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.viewmodel.AutoReplyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditAutoReplyMessageScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: AutoReplyViewModel = hiltViewModel(),
    autoReplyId: Long = -1L,
) {
    val autoReplyMessage by viewModel.autoReplyMessage.collectAsState()
    val autoReplyTitle by viewModel.autoReplyTitle.collectAsState()
    val autoReplyType by viewModel.autoReplyType.collectAsState()
    val transactionAmount by viewModel.transactionAmount.collectAsState()
    val isActive by viewModel.isActive.collectAsState()
    val showAmountInput by viewModel.showAmountInput.collectAsState()
    val updateSuccess by viewModel.updateSuccess.collectAsState()
    val autoReplyPlaceHolders = AutoReplyPlaceHolder.allPlaceHolders()

    LaunchedEffect(autoReplyId) {
        if (autoReplyId > 0) {
            viewModel.getAutoReplyById(autoReplyId)
        }
    }

    LaunchedEffect(updateSuccess) {
        if (updateSuccess) {
            navController.popBackStack()
            viewModel.resetSuccessStatus()
        }
    }

    Scaffold(
        modifier = Modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (autoReplyId > 0) "Edit AutoReply" else "Create AutoReply"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Horizontal
                    )
                )
                .verticalScroll(rememberScrollState())
        ) {
            EditAutoReplyMessageScreenContent(
                title = autoReplyTitle,
                message = autoReplyMessage,
                transactionAmount = transactionAmount,
                selectedAutoReplyType = autoReplyType,
                isActive = isActive,
                isUpdate = autoReplyId > 0,
                showAmountInput = showAmountInput,
                autoReplyPlaceHolders = autoReplyPlaceHolders,
                onTitleChanged = { viewModel.onAutoReplyTitleChanged(it) },
                onMessageChanged = { viewModel.onAutoReplyMessageChanged(it) },
                onAutoReplyTypeSelected = { type -> viewModel.onAutoReplyTypeChanged(type) },
                onTransactionAmountChanged = { viewModel.onTransactionAmountChanged(it) },
                onIsActiveChanged = { viewModel.onIsActiveChanged(it) },
                onToggleAmountInput = { viewModel.toggleAmountInputVisibility() },
                onSave = { viewModel.updateAutoReply() },
                onDelete = { viewModel.deleteAutoReply(autoReplyId) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditAutoReplyMessageScreenContent(
    title: String,
    message: String,
    transactionAmount: String,
    isUpdate: Boolean = true,
    selectedAutoReplyType: AutoReplyType?,
    isActive: Boolean,
    showAmountInput: Boolean,
    autoReplyPlaceHolders: List<AutoReplyPlaceHolder>,
    onTitleChanged: (String) -> Unit,
    onMessageChanged: (String) -> Unit,
    onAutoReplyTypeSelected: (AutoReplyType) -> Unit,
    onTransactionAmountChanged: (String) -> Unit,
    onIsActiveChanged: (Boolean) -> Unit,
    onToggleAmountInput: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirm Delete") },
            text = { Text("Are you sure you want to delete this auto-reply message?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Title field
        OutlinedTextField(
            value = title,
            onValueChange = { onTitleChanged(it) },
            label = { Text("Name of AutoReply") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Words
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Trigger conditions section
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    "Trigger Conditions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AutoReplyType.entries.toTypedArray().forEach { type ->
                        FilterChip(
                            selected = selectedAutoReplyType == type,
                            onClick = {
                                onAutoReplyTypeSelected(type)
                            },
                            label = { Text(type.displayName) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Amount section with toggle
                if (showAmountInput) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = transactionAmount,
                            onValueChange = { onTransactionAmountChanged(it) },
                            label = { Text("Amount") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            placeholder = { Text("E.g., 20") }
                        )

                        IconButton(onClick = { onToggleAmountInput() }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove amount",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = { onToggleAmountInput() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add amount",
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("Add Amount")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Preview of the combined trigger condition
                val previewText = buildPreviewText(selectedAutoReplyType, transactionAmount)
                Text(
                    text = "Will trigger on: $previewText",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active status checkbox
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isActive) "Deactivate" else "Activate",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.clickable {
                    onIsActiveChanged(!isActive)
                }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = isActive,
                onCheckedChange = { onIsActiveChanged(it) },
                modifier = Modifier.scale(.8f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "PlaceHolders: ")
        Spacer(modifier = Modifier.height(8.dp))

        autoReplyPlaceHolders.forEach { placeholder ->
            Text(text = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                ) {
                    append(placeholder.key)
                }
                withStyle(
                    style = SpanStyle(
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp
                    )
                ) {
                    append(" - ${placeholder.description}")
                }
            })
        }

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = message,
            onValueChange = { onMessageChanged(it) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Sentences
            ),
            label = { Text("Reply Message") },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 100.dp),
            textStyle = TextStyle(
                fontSize = 18.sp,
                lineHeight = 32.sp,
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        if (isUpdate) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        keyboardController?.hide()
                        showDeleteDialog = true
                    }
                ) {
                    Text(
                        text = "Delete AutoReply",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        CustomButton(
            primary = true,
            onClick = {
                keyboardController?.hide()
                onSave()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isUpdate) "Update" else "Create",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun buildPreviewText(
    selectedAutoReplyType: AutoReplyType?,
    transactionAmount: String,
): String {
    if (selectedAutoReplyType == null) {
        return "No triggers selected"
    }

    return if (transactionAmount.isNotBlank()) {
        "${selectedAutoReplyType.displayName} with amount $transactionAmount"
    } else {
        selectedAutoReplyType.displayName
    }
}

@Preview(showBackground = true)
@Composable
private fun EditAutoReplyMessageScreenPreview() {
    val autoReplyPlaceHolders = listOf(
        AutoReplyPlaceHolder.FirstName,
        AutoReplyPlaceHolder.Surname,
        AutoReplyPlaceHolder.MpesaCode
    )

    EditAutoReplyMessageScreenContent(
        title = "Transaction Failed Response",
        message = "Thank you for your purchase",
        transactionAmount = "1000",
        isUpdate = true,
        selectedAutoReplyType = AutoReplyType.FAILED,
        isActive = true,
        showAmountInput = true,
        autoReplyPlaceHolders = autoReplyPlaceHolders,
        onTitleChanged = {},
        onMessageChanged = {},
        onAutoReplyTypeSelected = {},
        onTransactionAmountChanged = {},
        onIsActiveChanged = {},
        onToggleAmountInput = {},
        onSave = {},
        onDelete = {},
    )
}
