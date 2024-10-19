package com.example.bingwahybrid.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bingwahybrid.ui.components.CustomButton
import com.example.bingwahybrid.ui.viewmodel.PrefsViewModel

@Composable
fun SimSetup(onSimSetup: () -> Unit, viewModel: PrefsViewModel = hiltViewModel()) {
    val selectedUssdSim by viewModel.ussdSimSlot.collectAsState()
    val paymentSimSlots by viewModel.paymentSimSlots.collectAsState()

    var selectedPaymentSim1 by remember { mutableStateOf(paymentSimSlots.contains(1)) }
    var selectedPaymentSim2 by remember { mutableStateOf(paymentSimSlots.contains(2)) }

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
            modifier = Modifier
                .padding(bottom = 8.dp)
                .align(Alignment.Start)
                .padding(start = 30.dp)
        )
        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Checkbox(
                checked = selectedPaymentSim1,
                onCheckedChange = { selectedPaymentSim1 = it }
            )
            Text(text = "SIM 1", modifier = Modifier.padding(start = 8.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Checkbox(
                checked = selectedPaymentSim2,
                onCheckedChange = { selectedPaymentSim2 = it }
            )
            Text(text = "SIM 2", modifier = Modifier.padding(start = 8.dp))
        }

        Text(
            text = "Choose sim card to run USSD?",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .padding(bottom = 8.dp)
                .align(Alignment.Start)
                .padding(start = 30.dp)
        )
        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            RadioButton(
                selected = selectedUssdSim == 1,
                onClick = { viewModel.setUssdSimSlot(1) }
            )
            Text(text = "SIM 1", modifier = Modifier.padding(start = 8.dp))
            Spacer(modifier = Modifier.width(16.dp))
            RadioButton(
                selected = selectedUssdSim == 2,
                onClick = { viewModel.setUssdSimSlot(2) }
            )
            Text(text = "SIM 2", modifier = Modifier.padding(start = 8.dp))
        }

        Spacer(modifier = Modifier.height(32.dp))
        CustomButton(
            text = "Finish",
            onClick = {
                if (selectedPaymentSim1) viewModel.addPaymentsSimSlot(1)
                if (selectedPaymentSim2) viewModel.addPaymentsSimSlot(2)
                onSimSetup()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}