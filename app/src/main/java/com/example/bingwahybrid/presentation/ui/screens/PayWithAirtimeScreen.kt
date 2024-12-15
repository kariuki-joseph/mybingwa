package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.model.Subscription
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.ui.components.PaymentSuccessDialog
import com.example.bingwahybrid.presentation.ui.components.ValidatedTextField
import com.example.bingwahybrid.presentation.viewmodel.MakePaymentViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayWithAirtimeScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController? = null,
    viewModel: MakePaymentViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val subscription by viewModel.subscription.collectAsState()
    val airtimeNumberError by viewModel.airtimeNumberError.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val subscriptionResponse by viewModel.subscriptionResponse.collectAsState()
    val subscriptionSuccess by viewModel.subscriptionSuccess.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    LaunchedEffect(subscriptionResponse) {
        subscriptionResponse?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSubscriptionResponseMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pay With Airtime") },
                navigationIcon = {
                    IconButton(onClick = { navController?.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            PayWithAirtimeScreenContent(
                subscription = subscription,
                airtimeNumberError = airtimeNumberError,
                onPay = { airtimeNumber -> viewModel.payWithAirtime(airtimeNumber) },
                isLoading = isLoading
            )
        }
    }

    if (subscriptionSuccess) {
        PaymentSuccessDialog(onDismiss = {}, onFinishClick = {
            navController?.popBackStack(Route.Home.name, false)
        })
    }
}


@Composable
fun PayWithAirtimeScreenContent(
    subscription: Subscription?,
    airtimeNumberError: String? = null,
    onPay: (airtimeNumber: String) -> Unit,
    isLoading: Boolean = false,
) {
    var airtimeNumber by remember { mutableStateOf("") }

    Column {
        OutlinedTextField(
            value = subscription?.price.toString(),
            readOnly = true,
            onValueChange = { },
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        ValidatedTextField(
            value = airtimeNumber,
            onValueChange = { airtimeNumber = it },
            label = "Airtime Number",
            isError = airtimeNumberError != null,
            errorMessage = airtimeNumberError,
            keyboardType = KeyboardType.Phone,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
        CustomButton(
            onClick = { onPay(airtimeNumber) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = if (isLoading) "Paying..." else "Pay KES ${subscription?.price ?: 0}")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PayWithAirtimeScreenPreview() {
    val subscription = Subscription(
        id = UUID.randomUUID(),
        name = "Daily Plan",
        price = 1000,
        description = "Enjoy exclusive features and benefits.",
        duration = (10*60*100),
        isSubscribed = true,
        expiryTime = System.currentTimeMillis() + (30 * 24 * 60 * 60 * 1000)
    )

    PayWithAirtimeScreenContent(
        subscription = subscription,
        airtimeNumberError = null,
        onPay = {},
        isLoading = true
    )
}