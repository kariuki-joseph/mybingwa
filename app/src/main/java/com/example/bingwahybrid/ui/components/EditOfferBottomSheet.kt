package com.example.bingwahybrid.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.ui.viewmodel.EditOfferViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditOfferBottomSheet(
    viewModel: EditOfferViewModel,
    onDismiss: () -> Unit
) {
    val ussdCode by viewModel.ussdCode.collectAsState()
    val offerName by viewModel.offerName.collectAsState()
    val validity by viewModel.validity.collectAsState()
    val price by viewModel.price.collectAsState()
    val validityOptions = viewModel.validityOptions

    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Edit Offer")
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Close"
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = ussdCode,
                onValueChange = { viewModel.updateUssdCode(it) },
                label = { Text("USSD Code") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = offerName,
                onValueChange = { viewModel.updateOfferName(it) },
                label = { Text("Offer Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            ExposedDropdownMenuBox(
                expanded = false,
                onExpandedChange = { },
            ) {
                OutlinedTextField(
                    value = validity,
                    onValueChange = { viewModel.updateValidity(it) },
                    label = { Text("Validity") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = false) },
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = false,
                    onDismissRequest = { },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    validityOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = { viewModel.updateValidity(option) }

                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = price.toString(),
                onValueChange = { viewModel.updatePrice(it.toInt()) },
                label = { Text("Price") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            CustomButton(
                primary = true,
                onClick = {
                    viewModel.updateOffer()
                    onDismiss()
                },
                text = "Update",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}