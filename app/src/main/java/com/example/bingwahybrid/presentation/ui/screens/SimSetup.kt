package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.viewmodel.PrefsViewModel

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
            text = "Sim Setup",
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "SIM to receive payments",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(start = 30.dp)
        )
        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.SimCard, contentDescription = "SIM")
            Text(text = "SIM 1", modifier = Modifier.padding(start = 8.dp))
            Spacer(modifier = Modifier.weight(1f))
            Switch(
                checked = selectedPaymentSim1,
                onCheckedChange = { selectedPaymentSim1 = it }
            )
        }

        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.SimCard, contentDescription = "SIM")
            Text(text = "SIM 2", modifier = Modifier.padding(start = 8.dp))
            Spacer(modifier = Modifier.weight(1f))
            Switch(
                checked = selectedPaymentSim2,
                onCheckedChange = { selectedPaymentSim2 = it }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Bingwa SIM (To run USSDs)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(start = 30.dp)
        )

        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.SimCard, contentDescription = "SIM")
            Text(text = "SIM 1", modifier = Modifier.padding(start = 8.dp))
            Spacer(modifier = Modifier.weight(1f))
            Switch(
                checked = selectedUssdSim == 1,
                onCheckedChange = {
                    if (it) viewModel.setUssdSimSlot(1)
                }
            )
        }

        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.SimCard, contentDescription = "SIM")
            Text(text = "SIM 2", modifier = Modifier.padding(start = 8.dp))
            Spacer(modifier = Modifier.weight(1f))
            Switch(
                checked = selectedUssdSim == 2,
                onCheckedChange = {
                    if (it) viewModel.setUssdSimSlot(2)
                }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
        CustomButton(
            onClick = {
                if (selectedPaymentSim1) viewModel.addPaymentsSimSlot(1)
                if (selectedPaymentSim2) viewModel.addPaymentsSimSlot(2)
                onSimSetup()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ){
            Text("Finish")
        }
    }
}