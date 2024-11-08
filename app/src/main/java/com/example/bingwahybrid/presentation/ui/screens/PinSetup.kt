package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.presentation.ui.components.Keypad
import com.example.bingwahybrid.presentation.ui.components.PinRow
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.viewmodel.PinSetupViewModel
import com.example.bingwahybrid.domain.utils.SnackbarManager

@Composable
fun PinSetup(
    modifier: Modifier = Modifier,
    navController: NavHostController? = null,
    viewModel: PinSetupViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val pin by viewModel.pin.collectAsState()
    val confirmPin by viewModel.confirmPin.collectAsState()
    val isConfirming by viewModel.isConfirming.collectAsState()
    val isPinError by viewModel.isPinError.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val pinSetupSuccess by viewModel.pinSetupSuccess.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    LaunchedEffect(pinSetupSuccess) {
        if (pinSetupSuccess) {
            navController?.navigate(Route.Home.name)
        }
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        content = { innerPadding ->
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = when {
                            isPinError -> "PIN Mismatch!"
                            isConfirming -> "Confirm your PIN"
                            else -> "Setup your PIN"
                        },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        "Please enter a 4-digit PIN to secure your account",
                        style = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    PinRow(
                        pin = if (isConfirming) confirmPin else pin,
                        isLoading = isLoading,
                        hasError = isPinError,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Keypad(
                        onNumberClick = { number -> viewModel.onNumberClick(number) },
                        onDeleteClick = { viewModel.onDeletePin() },
                        onFingerprintClick = {},
                        pin = if (isConfirming) confirmPin else pin,
                    )
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewSetupPinScreen() {
    PinSetup()
}