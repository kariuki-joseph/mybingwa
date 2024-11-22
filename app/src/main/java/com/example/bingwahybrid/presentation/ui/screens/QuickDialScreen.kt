package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.data.enums.OfferType
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.viewmodel.QuickDialViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickDialScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: QuickDialViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()

    val customerPhone by viewModel.customerPhone.collectAsState()
    val offers by viewModel.offers.collectAsState()
    val selectedOffer by viewModel.selectedOffer.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isDialing by viewModel.isDialing.collectAsState()
    val ussdDialSuccess by viewModel.ussdDialSuccess.collectAsState()

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    LaunchedEffect(ussdDialSuccess) {
        if (ussdDialSuccess) {
            SnackbarManager.showMessage(scope, "Dail Success")
        }
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Quick Dial") }, navigationIcon = {
            IconButton(onClick = {
                navController.popBackStack()
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        })
    }) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            QuickDialScreenContent(
                offers = offers,
                customerPhone = customerPhone,
                onCustomerPhoneChanged = { phone -> viewModel.onCustomerPhoneChanged(phone) },
                onOfferChanged = { offer -> viewModel.onSelectOffer(offer) },
                onDial = {
                    viewModel.dial()
                },
                selectedOffer = selectedOffer,
                isDialing = isDialing
            )
        }
    }
}


@Composable
fun QuickDialScreenContent(
    offers: List<Offer>,
    selectedOffer: Offer?,
    isDialing: Boolean = false,
    customerPhone: String,
    onCustomerPhoneChanged: (phone: String) -> Unit,
    onOfferChanged: (Offer) -> Unit,
    onDial: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = customerPhone,
            onValueChange = { onCustomerPhoneChanged(it) },
            label = { Text("Enter Customer Phone") },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f) // Ensure it occupies remaining space
                .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(offers) { offer ->
                OfferListItem(
                    offer = offer,
                    isSelected = offer == selectedOffer,
                    onClick = { onOfferChanged(offer) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        CustomButton(modifier = Modifier.fillMaxWidth(), onClick = { onDial() }) {
            if (isDialing) {
                CircularProgressIndicator(
                    modifier = Modifier.wrapContentHeight()
                )
            } else {
                Text("Dial")
            }
        }
    }
}

@Composable
fun OfferListItem(
    offer: Offer,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val lighterPrimaryColor = primaryColor.copy(alpha = 0.2f)
    val backgroundColor = if (isSelected) lighterPrimaryColor else MaterialTheme.colorScheme.surfaceVariant

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(offer.name, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Ksh ${offer.price}", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Code: ${offer.ussdCode}", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Type: ${offer.type.name}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun QuickDialScreenPreview() {
    val offers = listOf(
        Offer(
            id = UUID.randomUUID(),
            name = "Offer 1",
            ussdCode = "*123#",
            price = 100,
            type = OfferType.DATA
        ),
        Offer(
            id = UUID.randomUUID(),
            name = "Offer 2",
            ussdCode = "*124#",
            price = 200,
            type = OfferType.DATA
        ),
        Offer(
            id = UUID.randomUUID(),
            name = "Offer 3",
            ussdCode = "*125#",
            price = 50,
            type = OfferType.SMS
        ),
        Offer(
            id = UUID.randomUUID(),
            name = "Offer 4",
            ussdCode = "*126#",
            price = 30,
            type = OfferType.DATA
        ),
        Offer(
            id = UUID.randomUUID(),
            name = "Offer 5",
            ussdCode = "*127#",
            price = 500,
            type = OfferType.DATA
        ),
    )


    QuickDialScreenContent(
        offers = offers,
        customerPhone = "0712345678",
        onCustomerPhoneChanged = {},
        onDial = {},
        onOfferChanged = {},
        selectedOffer = offers[1],
        isDialing = false
    )
}