package com.example.bingwahybrid.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.bingwahybrid.ui.components.CustomButton
import com.example.bingwahybrid.ui.viewmodel.PrefsViewModel

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: PrefsViewModel = hiltViewModel()
) {
    val selectedUssdSim by viewModel.ussdSimSlot.collectAsState()
    val paymentSimSlots by viewModel.paymentSimSlots.collectAsState()

    var selectedPaymentSim1 by remember { mutableStateOf(paymentSimSlots.contains(1)) }
    var selectedPaymentSim2 by remember { mutableStateOf(paymentSimSlots.contains(2)) }

    DrawerScaffoldScreen(
        navController = navController,
        topBarTitle = "Settings"
    ) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Sim Setup",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = "Sim Card to receive payments",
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

            Text("Bingwa Sim Card",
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
                text = "Update",
                onClick = {
                    if (selectedPaymentSim1) viewModel.addPaymentsSimSlot(1)
                    if (selectedPaymentSim2) viewModel.addPaymentsSimSlot(2)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    SettingsScreen(navController = rememberNavController())
}