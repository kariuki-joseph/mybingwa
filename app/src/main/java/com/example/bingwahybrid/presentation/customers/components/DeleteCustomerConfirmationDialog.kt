package com.example.bingwahybrid.presentation.customers.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun DeleteCustomerConfirmationDialog(
    showDialog: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    selectedCount: Int = 1,
) {
    if (showDialog) {
        val message = if (selectedCount > 1) {
            "Deleting these contacts will also delete all transactions made by them. Proceed?"
        } else {
            "This action will also delete all transactions made by this customer. Proceed?"
        }

        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = if (selectedCount > 1) "Delete Contacts" else "Confirm Delete")
            },
            text = {
                Text(text = message)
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
private fun DeleteCustomerConfirmationDialogPreview() {
    MaterialTheme {
        DeleteCustomerConfirmationDialog(
        showDialog = true,
        onConfirm = {},
        onDismiss = {},
        )
    }
}
