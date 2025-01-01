package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.model.Customer


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCustomerBottomSheet(
    scaffoldState: BottomSheetScaffoldState,
    customerName: String,
    accountBalance: String,
    customerPhone: String,
    isLoading: Boolean,
    deleteSuccess: Boolean,
    onCustomerNameChanged: (String) -> Unit,
    onAccountBalanceChanged: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    BottomSheetScaffold(
        scaffoldState = scaffoldState, sheetContent = {
            BottomSheetContent(
                customerName = customerName,
                accountBalance = accountBalance,
                customerPhone = customerPhone,
                onCustomerNameChanged = onCustomerNameChanged,
                onAccountBalanceChanged = onAccountBalanceChanged,
                onSave = onSave,
                isLoading = isLoading,
                deleteSuccess = deleteSuccess,
                onDelete = onDelete,
                onDismiss = onDismiss
            )
        }, sheetPeekHeight = 500.dp
    ) {
        // Empty main content to allow bottom sheet to be displayed directly
    }
}

@Composable
private fun BottomSheetContent(
    customerName: String,
    accountBalance: String,
    customerPhone: String,
    deleteSuccess: Boolean,
    isLoading: Boolean,
    onCustomerNameChanged: (String) -> Unit,
    onAccountBalanceChanged: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit = {}
) {
    var showDeleteCustomerDialog by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(deleteSuccess) {
        if(deleteSuccess){ showDeleteCustomerDialog = false }
    }

    Column(
        modifier = Modifier
            .imePadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = {
                showDeleteCustomerDialog = true
            }) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete Offer"
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = customerName,
            onValueChange = { onCustomerNameChanged(it) },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Text),
            label = { Text("Customer Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = customerPhone,
            readOnly = true,
            onValueChange = { },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
            label = { Text("Customer Phone") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = accountBalance,
            onValueChange = { onAccountBalanceChanged(it) },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
            label = { Text("Account Balance") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        CustomButton(
            primary = true,
            onClick = onSave,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Text(
                    text = "Update",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }

    DeleteCustomerConfirmationDialog(
        showDialog = showDeleteCustomerDialog,
        onConfirm = onDelete,
        onDismiss = {
            keyboardController?.hide()
            showDeleteCustomerDialog = false
            onDismiss()
        }
    )
}


@Composable
fun DeleteCustomerConfirmationDialog(
    showDialog: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = "Confirm Delete")
            },
            text = {
                Text(text = "This action will also delete all transactions made by this customer. Proceed?")
            },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text(text = "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EditCustomerBottomSheetPreview(modifier: Modifier = Modifier) {

    val customer = Customer(
        id = 2,
        name = "Kim Jong",
        phone = "0758826553",
        accountBalance = 20,
        lastPurchaseTime = System.currentTimeMillis() - 86400000
    )

    BottomSheetContent(
        customerName = customer.name,
        customerPhone = customer.phone,
        accountBalance = customer.accountBalance.toString(),
        isLoading = false,
        deleteSuccess = false,
        onCustomerNameChanged = {},
        onAccountBalanceChanged = {},
        onSave = {},
        onDelete = {},
    )
}