package com.example.bingwahybrid.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bingwahybrid.ui.components.CustomButton
import com.example.bingwahybrid.ui.viewmodel.OffersViewModel
import com.example.bingwahybrid.utils.NavigationEvent
import com.example.bingwahybrid.utils.NavigationManager
import com.example.bingwahybrid.utils.SnackbarManager
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditOfferScreen(
    onBackClick: () -> Unit,
    viewModel: OffersViewModel = hiltViewModel(),
    offerId: UUID,
) {
    val scope = rememberCoroutineScope()
    val offerDetails by viewModel.offerDetails.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    val navigationEvent by NavigationManager.navigationEvent.collectAsState()

    LaunchedEffect(offerId) {
        viewModel.getOfferById(offerId)
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }
    LaunchedEffect(navigationEvent) {
        navigationEvent?.let {
            when(it) {
                is NavigationEvent.Back -> {
                    onBackClick()
                }
                is NavigationEvent.To -> {
                    // navigate to the specified route
                }
            }

            NavigationManager.resetNavigationEvent()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit com.example.bingwahybrid.ui.screens.Offer") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.deleteOffer() }) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete com.example.bingwahybrid.ui.screens.Offer"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = offerDetails.offerName,
                onValueChange = { viewModel.updateOfferDetails(offerDetails.copy(offerName = it)) },
                label = { Text("com.example.bingwahybrid.ui.screens.Offer Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = offerDetails.ussdCode,
                onValueChange = { viewModel.updateOfferDetails(offerDetails.copy(ussdCode = it)) },
                label = { Text("USSD Code e.g. *188*6*1*BH*1#") },
                keyboardOptions = KeyboardOptions.Default.copy(capitalization = KeyboardCapitalization.Characters),                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = offerDetails.price,
                onValueChange = { viewModel.updateOfferDetails(offerDetails.copy(price = it)) },
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                label = { Text("Price e.g. 20") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            CustomButton(
                primary = true,
                onClick = { viewModel.updateOffer() },
                text = "Update",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}