package com.example.bingwahybrid.presentation.settings.general.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun DeactivateStrictModeOffersDialog(
    modifier: Modifier = Modifier,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Deactivate Strict Mode?") },
        text = {
            Text("Strict mode depends on this setting. Continuing will remove strict mode for all data offers.")
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Continue", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


@Preview(showBackground = true)
@Composable
private fun PreviewDialog() {
    DeactivateStrictModeOffersDialog(
        onConfirm = {},
        onDismiss = {}
    )
}