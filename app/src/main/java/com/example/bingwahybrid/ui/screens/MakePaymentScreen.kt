package com.example.bingwahybrid.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MakePaymentScreen(modifier: Modifier = Modifier, onBackClick: () -> Unit) {

    var amount by remember { mutableIntStateOf(1) }
    val mpesaNumber by remember { mutableStateOf("011662464") }
    var showConfirmationDialog by remember { mutableStateOf(false) }
    var payViaStkPush by remember { mutableStateOf(true) }
    val clipboardManager: ClipboardManager = LocalClipboardManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Make Payment") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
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
            Spacer(modifier = Modifier.height(8.dp))
            Text("Pay with M-Pesa", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))

            Row {
                Column(
                    modifier = Modifier
                        .weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { payViaStkPush = true }
                    ) {
                        RadioButton(
                            selected = payViaStkPush,
                            onClick = { payViaStkPush = true }
                        )
                        Text("STK Push")
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { payViaStkPush = false }
                    ) {
                        RadioButton(
                            selected = !payViaStkPush,
                            onClick = { payViaStkPush = false }
                        )
                        Text("Follow Instructions")
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (payViaStkPush) {
                OutlinedTextField(
                    value = amount.toString(),
                    readOnly = true,
                    onValueChange = { amount = it.toInt() },
                    label = { Text("Amount") }
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = mpesaNumber,
                    onValueChange = { },
                    label = { Text("M-Pesa Number") }
                )

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        showConfirmationDialog = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pay KES $amount")
                }
            }
            if (!payViaStkPush) {
                Column {
                    Text("Follow the instructions below to complete payment:")
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("1. Go to M-Pesa")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("2. Select Lipa na M-Pesa")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("3. Select Buy Goods and Services")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = buildAnnotatedString {
                            append("4. Enter Till Number ")
                            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                append("123456")
                            }
                        })
                        IconButton(onClick = {
                            clipboardManager.setText(AnnotatedString("123456"))
                        }) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Till Number"
                            )
                        }
                    }
                    Text(text = buildAnnotatedString {
                        append("5. Enter amount ")
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("KES $amount")
                        }
                    })
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("6. Enter your M-Pesa PIN")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("7. Confirm the transaction")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("8. You will receive a confirmation SMS")
                }
            }
        }
    }

    if (showConfirmationDialog) {
        BasicAlertDialog(
            onDismissRequest = { showConfirmationDialog = false },
        ) {
            Surface(
                modifier = Modifier
                    .wrapContentWidth()
                    .wrapContentHeight(),
                shape = MaterialTheme.shapes.medium,
                tonalElevation = AlertDialogDefaults.TonalElevation
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Confirm Payment", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(R.drawable.send_money),
                            contentDescription = "Send Money",
                            modifier = Modifier.size(180.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = buildAnnotatedString {
                            append("A prompt will be sent to ")
                            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                append(mpesaNumber)
                            }
                            append(" to confirm payment of ")
                            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                append("KES ${amount}. ")
                            }
                            append("Enter your M-Pesa PIN to accept")
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row {
                        TextButton(
                            onClick = {
                                showConfirmationDialog = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Button(
                            onClick = {
                                showConfirmationDialog = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Pay")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MakePaymentScreenPreview() {
    MakePaymentScreen(onBackClick = {})
}