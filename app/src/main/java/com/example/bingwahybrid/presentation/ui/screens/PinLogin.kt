package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.presentation.ui.components.Keypad
import com.example.bingwahybrid.presentation.ui.components.PinRow
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.viewmodel.PinLoginViewModel
import com.example.bingwahybrid.domain.utils.SnackbarManager

@Composable
fun PinLogin(
    modifier: Modifier = Modifier,
    navController: NavHostController? = null,
    viewModel: PinLoginViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val pin by viewModel.pin.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val loginSuccess by viewModel.loginSuccess.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    LaunchedEffect(loginSuccess) {
        if (loginSuccess) {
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
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = "Enter your PIN",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    PinRow(pin = pin, isLoading = isLoading, modifier  = Modifier.padding(bottom = 16.dp))
                    Keypad(
                        onNumberClick = { number -> viewModel.onNumberClick(number) },
                        onDeleteClick = { viewModel.onDeletePin() }
                    )
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun PinLoginPreview() {
    PinLogin()
}