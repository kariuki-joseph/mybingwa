package com.example.bingwahybrid.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bingwahybrid.ui.viewmodel.OffersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditOfferBottomSheet(
    viewModel: OffersViewModel = hiltViewModel()
) {
    val offerDetails by viewModel.offerDetails.collectAsState()
    val validityOptions = viewModel.validityOptions
    val expanded by viewModel.expanded.collectAsState()

    ModalBottomSheet(
        onDismissRequest = { viewModel.onDismissEditOffer() },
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
                IconButton(onClick = { viewModel.onDismissEditOffer() }) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Close"
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = offerDetails.ussdCode,
                onValueChange = { viewModel.updateOfferDetails(offerDetails.copy(ussdCode = it)) },
                label = { Text("USSD Code") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = offerDetails.offerName,
                onValueChange = { viewModel.updateOfferDetails(offerDetails.copy(offerName = it)) },
                label = { Text("Offer Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { viewModel.updateExpanded(it) },
            ) {
                OutlinedTextField(
                    value = offerDetails.validity,
                    onValueChange = { viewModel.updateOfferDetails(offerDetails.copy(validity = it)) },
                    label = { Text("Validity") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { viewModel.updateExpanded(false) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    validityOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = { viewModel.updateOfferDetails(offerDetails.copy(validity = option)) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = offerDetails.price,
                onValueChange = { viewModel.updateOfferDetails(offerDetails.copy(price = it)) },
                label = { Text("Price") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            CustomButton(
                primary = true,
                onClick = {
                    viewModel.updateOffer()
                },
                text = "Update",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}