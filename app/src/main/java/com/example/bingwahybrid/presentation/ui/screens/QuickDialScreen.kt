package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.data.enums.OfferType
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.utils.SnackbarManager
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
            SnackbarManager.showMessage(scope, "Dial Success")
            viewModel.onCustomerPhoneChanged("")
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
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .fillMaxSize()
                .imePadding()
        ) {
            QuickDialScreenContent(
                offers = offers,
                customerPhone = customerPhone,
                onCustomerPhoneChanged = { phone -> viewModel.onCustomerPhoneChanged(phone) },
                onOfferChanged = { offer ->
                    val newOffer = if (offer == selectedOffer) null else offer
                    viewModel.onSelectOffer(newOffer)
                },
                onDial = { viewModel.dial() },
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
        Box(modifier = Modifier.weight(1f)) {
            LazyVerticalGrid(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(offers) { offer ->
                    SelectionChip(
                        offer = offer,
                        isSelected = offer == selectedOffer,
                        onClick = { onOfferChanged(offer) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = customerPhone,
            onValueChange = { onCustomerPhoneChanged(it) },
            label = { Text("Customer Phone") },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                if (isDialing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    IconButton(
                        onClick = { onDial() },
                        modifier = Modifier
                            .padding(8.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Phone,
                            contentDescription = "Dial",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        )
    }
}

@Composable
fun SelectionChip(
    offer: Offer,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        onClick = onClick,
        label = {
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    ) {
                        append("Ksh ${offer.price}")
                    }
                    withStyle(
                        style = SpanStyle(
                            fontSize = 10.sp
                        )
                    ) {
                        append(" -> ${offer.name}")
                    }
                },
                style = MaterialTheme.typography.bodyMedium
            )
        },
        selected = isSelected,
        leadingIcon = if (isSelected) {
            {
                Icon(
                    imageVector = Icons.Filled.Done,
                    contentDescription = "Done icon",
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            }
        } else {
            null
        },
    )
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