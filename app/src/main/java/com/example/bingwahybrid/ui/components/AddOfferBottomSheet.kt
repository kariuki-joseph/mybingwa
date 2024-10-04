package com.example.bingwahybrid.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bingwahybrid.ui.viewmodel.OffersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOfferBottomSheet(
    viewModel: OffersViewModel = hiltViewModel(),
) {
    val offerDetails by viewModel.offerDetails.collectAsState()
    val validityOptions = viewModel.validityOptions
    val expanded by viewModel.expanded.collectAsState()

    ModalBottomSheet(
        onDismissRequest = { viewModel.onDismissAddOffer() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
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
                onClick = { viewModel.saveOffer() },
                text = "Add Offer",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}