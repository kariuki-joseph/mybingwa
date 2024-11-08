package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.viewmodel.OtpVerificationViewModel
import com.example.bingwahybrid.domain.utils.SnackbarManager

@Composable
fun OtpVerificationScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController? = null,
    viewModel: OtpVerificationViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    val otpCode by viewModel.otp.collectAsState()
    val timerSeconds by viewModel.timerSeconds.collectAsState()
    val email by viewModel.email.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val otpVerificationSuccess by viewModel.otpVerificationSuccess.collectAsState()

    LaunchedEffect(otpVerificationSuccess) {
        if (otpVerificationSuccess) {
            navController?.navigate(Route.PinSetup.name)
        }
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("OTP VERIFICATION", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(MaterialTheme.typography.bodyLarge.toSpanStyle()) {
                    append("Enter the 6-digit code sent to ")
                }
                withStyle(
                    MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        .toSpanStyle()
                ) {
                    append(email)
                }
            },
            style = MaterialTheme.typography.bodyLarge.copy(
                textAlign = TextAlign.Center,
            ),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = formatTime(timerSeconds),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )

        Spacer(modifier = Modifier.height(24.dp))

        OTPInputBoxes(otpCode)

        Spacer(modifier = Modifier.height(8.dp))

        OtpResendText {
            viewModel.resendOtp()
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                viewModel.verifyOtp()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text(
                "Submit",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }

        if (isLoading) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
        }
    }
}

// Format the timer display as MM:SS
@Composable
fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val secondsLeft = seconds % 60
    return String.format("%02d:%02d", minutes, secondsLeft)
}

@Composable
fun OTPInputBoxes(otpCode: MutableList<String>) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        otpCode.forEachIndexed { index, _ ->
            OutlinedTextField(
                value = otpCode[index],
                onValueChange = { value ->
                    if (value.length <= 1) {
                        otpCode[index] = value
                        if (value.isNotEmpty() && index < otpCode.size - 1) {
                            // Move to the next input box
                            otpCode[index + 1] = ""
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        keyboardController?.hide() // Hide the keyboard when done
                    }
                ),
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.Transparent),
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
            )
        }
    }
}

@Composable
fun OtpResendText(onResendClick: () -> Unit) {
    val annotatedText = buildAnnotatedString {
        append("Didn't receive the code? ")
        pushStringAnnotation(
            tag = "RESEND",
            annotation = "resend"
        )
        withStyle(
            style = SpanStyle(
                color = MaterialTheme.colorScheme.primary,
                fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                fontWeight = MaterialTheme.typography.bodyLarge.fontWeight,
                textDecoration = TextDecoration.Underline // Optional: underline for emphasis
            )
        ) {
            append("Resend")
        }
        pop()
    }

    ClickableText(
        text = annotatedText,
        style = MaterialTheme.typography.bodyLarge,
        onClick = { offset ->
            annotatedText.getStringAnnotations(tag = "RESEND", start = offset, end = offset)
                .firstOrNull()?.let {
                    onResendClick()
                }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun OtpVerificationScreenPreview() {
    OtpVerificationScreen()
}
