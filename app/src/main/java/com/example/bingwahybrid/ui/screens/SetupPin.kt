package com.example.bingwahybrid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.ui.components.CustomButton
import com.example.bingwahybrid.ui.theme.backgroundLight

@Composable
fun SetupPinScreen(modifier: Modifier = Modifier, onPinSetup: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var isConfirming by remember { mutableStateOf(false) }
    var confirmedPin by remember { mutableStateOf("") }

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
                        text = if (isConfirming) "Confirm your PIN" else "Setup your PIN",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        for (i in 0 until 4) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .padding(4.dp)
                                    .background(
                                        color = if (i < pin.length) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                        shape = MaterialTheme.shapes.small
                                    )
                            )

                            Spacer(modifier = Modifier.width(12.dp))
                        }
                    }
                    Keypad(
                        onNumberClick = { number ->
                            if (pin.length < 4) {
                                pin += number
                            }
                            if (pin.length == 4 && !isConfirming) {
                                isConfirming = true
                                confirmedPin = pin
                                pin = ""
                            } else if (pin.length == 4) {
                                if (pin == confirmedPin) {
                                    // Handle PIN confirmed
                                } else {
                                    // Handle PIN mismatch
                                    pin = ""
                                }
                            }
                        },
                        onDeleteClick = {
                            if (pin.isNotEmpty()) {
                                pin = pin.dropLast(1)
                            }
                        }
                    )

                    CustomButton(
                        text = "Ok",
                        onClick = {
                            onPinSetup()
                        },
                    )
                }
            }
        }
    )
}
@Composable
fun Keypad(onNumberClick: (String) -> Unit, onDeleteClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        for (row in listOf("123", "456", "789", " 0D")) {
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                for (char in row) {
                    if (char == ' ') {
                        Spacer(modifier = Modifier.size(64.dp).padding(8.dp))
                    } else {
                        Button(
                            onClick = {
                                if (char == 'D') onDeleteClick() else onNumberClick(char.toString())
                            },
                            modifier = Modifier
                                .padding(8.dp)
                                .size(width = 80.dp, height = 80.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = backgroundLight,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            if (char == 'D') {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Text(
                                    text = char.toString(),
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSetupPinScreen() {
    SetupPinScreen(onPinSetup = {
//        navController.navigate("setup-pin")
    })
}