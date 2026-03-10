package com.example.bingwahybrid.presentation.community.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun OverwriteOfferDialog(
    showDialog: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = "Overwrite Offer")
            },
            text = {
                Text(text = "You have an existing offer with the same price. Do you want to replace it?")
            },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text(text = "Proceed")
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
