package com.example.bingwahybrid.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.ui.components.CustomButton

@Composable
fun SimSetup(onSimSetup: () -> Unit) {
    var selectedPaymentSim by remember { mutableIntStateOf(1) }
    var selectedUssdSim by remember { mutableIntStateOf(1) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Sim card slot setup",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold
            ),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text(
            text = "Choose sim card to receive payments?",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 8.dp).align(Alignment.Start).padding(start = 30.dp)
        )
        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            RadioButton(
                selected = selectedPaymentSim == 1,
                onClick = { selectedPaymentSim = 1 }
            )
            Text(text = "SIM 1", modifier = Modifier.padding(start = 8.dp))
            Spacer(modifier = Modifier.width(16.dp))
            RadioButton(
                selected = selectedPaymentSim == 2,
                onClick = { selectedPaymentSim = 2 }
            )
            Text(text = "SIM 2", modifier = Modifier.padding(start = 8.dp))
        }

        Text(
            text = "Choose sim card to run USSD?",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 8.dp).align(Alignment.Start).padding(start = 30.dp)
        )
        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            RadioButton(
                selected = selectedUssdSim == 1,
                onClick = { selectedUssdSim = 1 }
            )
            Text(text = "SIM 1", modifier = Modifier.padding(start = 8.dp))
            Spacer(modifier = Modifier.width(16.dp))
            RadioButton(
                selected = selectedUssdSim == 2,
                onClick = { selectedUssdSim = 2 }
            )
            Text(text = "SIM 2", modifier = Modifier.padding(start = 8.dp))
        }

        Spacer(modifier = Modifier.height(32.dp))
        CustomButton(
            text = "Finish",
            onClick = {
                onSimSetup()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SimSetupPreview() {
    SimSetup {
//        navController.navigate("home")
    }
}