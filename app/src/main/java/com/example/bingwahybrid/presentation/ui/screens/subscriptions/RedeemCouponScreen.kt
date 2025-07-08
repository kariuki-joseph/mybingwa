package com.example.bingwahybrid.presentation.ui.screens.subscriptions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bingwahybrid.presentation.theme.spacing
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.ui.components.ValidatedTextField
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.navigation.NavHostController
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bingwahybrid.presentation.viewmodel.RedeemCouponViewModel
import com.example.bingwahybrid.domain.utils.SnackbarManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.example.bingwahybrid.presentation.ui.components.PaymentSuccessDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RedeemCouponScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController? = null,
    viewModel: RedeemCouponViewModel = hiltViewModel(),
) {
    var couponCode by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    val isButtonEnabled = couponCode.isNotBlank() && !isError
    val scope = rememberCoroutineScope()
    val loading by viewModel.loading.collectAsState()
    val success by viewModel.success.collectAsState()
    val error by viewModel.error.collectAsState()
    var showSuccessDialog by remember { mutableStateOf(false) }

    // Show dialog when coupon is redeemed
    LaunchedEffect(success) {
        showSuccessDialog = success?.name != null
    }
    // Show error message if needed
    LaunchedEffect(error) {
        error?.let {
            SnackbarManager.showMessage(scope, it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Redeem Coupon") },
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
            ValidatedTextField(
                value = couponCode,
                onValueChange = {
                    val filtered = it.replace(" ", "").uppercase()
                    couponCode = filtered
                    isError = false // Reset error, actual error comes from backend
                },
                label = "Promo code / coupon",
                isError = isError,
                errorMessage = error,
                capitalize = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (isError) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            CustomButton(
                onClick = {
                    viewModel.redeemCoupon(couponCode, "subscription.bingwahybrid")
                },
                enabled = isButtonEnabled && !loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (loading) "Redeeming..." else "Apply",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }

    if (showSuccessDialog) {
        PaymentSuccessDialog(
            message = "You have successfully redeemed ${success?.name ?: ""}",
            onDismiss = { showSuccessDialog = false },
            onFinishClick = { showSuccessDialog = false }
        )
    }
}

