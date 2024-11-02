package com.example.bingwahybrid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.example.bingwahybrid.ui.components.Keypad

@Composable
fun PinSetup(modifier: Modifier = Modifier, onPinSetup: () -> Unit) {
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
                                        color = if (i < pin.length) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
                                            alpha = 0.2f
                                        ),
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

@Preview(showBackground = true)
@Composable
fun PreviewSetupPinScreen() {
    PinSetup(onPinSetup = {
//        navController.navigate("setup-pin")
    })
}