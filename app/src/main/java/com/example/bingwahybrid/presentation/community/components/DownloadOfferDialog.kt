package com.example.bingwahybrid.presentation.community.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun DownloadOfferDialog(
    showDialog: Boolean,
    defaultPrice: Int,
    hasExistingOfferAtPrice: Boolean,
    onConfirm: (Int) -> Unit,
    onConfirmReplace: () -> Unit,
    onEditPrice: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (showDialog) {
        var priceText by rememberSaveable(showDialog) { mutableStateOf(defaultPrice.toString()) }

        LaunchedEffect(defaultPrice, showDialog) {
            if (showDialog) {
                priceText = defaultPrice.toString()
            }
        }

        val parsedPrice = priceText.toIntOrNull()
        val canConfirm = parsedPrice != null && parsedPrice > 0

        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = if (hasExistingOfferAtPrice) {
                        "Replace Existing Offer?"
                    } else {
                        "Set Selling Price"
                    },
                )
            },
            text = {
                if (hasExistingOfferAtPrice) {
                    Text(
                        text = "An offer with amount $defaultPrice already exists. Overwrite?",
                    )
                } else {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { value ->
                            if (value.all { it.isDigit() }) {
                                priceText = value
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        label = { Text("Price") },
                    )
                }
            },
            confirmButton = {
                if (hasExistingOfferAtPrice) {
                    TextButton(onClick = onConfirmReplace) {
                        Text(text = "Replace")
                    }
                } else {
                    TextButton(
                        enabled = canConfirm,
                        onClick = {
                            parsedPrice?.let(onConfirm)
                        },
                    ) {
                        Text(text = "Download")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = if (hasExistingOfferAtPrice) onEditPrice else onDismiss) {
                    Text(text = if (hasExistingOfferAtPrice) "Edit Amount" else "Cancel")
                }
            }
        )
    }
}
