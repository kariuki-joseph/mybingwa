package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.data.enums.SimCard
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.viewmodel.PrefsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: PrefsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = { navController.popBackStack() },
) {
    val scope = rememberCoroutineScope()
    val paymentSimCards by viewModel.paymentSimCards.collectAsState()
    val ussdSimCard by viewModel.ussdSimCard.collectAsState()

    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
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
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            SettingsScreenContent(
                paymentSimCards = paymentSimCards,
                ussdSimCard = ussdSimCard,
                onPaymentSimChanged = { sim -> viewModel.onPaymentSimChanged(sim)},
                onUssdSimChanged = { sim -> viewModel.setUssdSimCard(sim) },
                onUpdateSettings = {
                    viewModel.updateSettings()
                }
            )
        }
    }
}

@Composable
fun SettingsScreenContent(
    paymentSimCards: List<SimCard>,
    ussdSimCard: SimCard,
    onPaymentSimChanged: (SimCard) -> Unit,
    onUssdSimChanged: (SimCard) -> Unit,
    onUpdateSettings: () -> Unit,
) {
    Column {
        Text(
            text = "Sim Setup",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text(
            text = "SIM to receive payments",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .padding(bottom = 8.dp)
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
                checked = paymentSimCards.contains(SimCard.SIM_ONE),
                onCheckedChange = { onPaymentSimChanged(SimCard.SIM_ONE) }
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
                checked = paymentSimCards.contains(SimCard.SIM_TWO),
                onCheckedChange = { onPaymentSimChanged(SimCard.SIM_TWO) }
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
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.SimCard, contentDescription = "SIM")
            Text(text = "SIM 1", modifier = Modifier.padding(start = 8.dp))
            Spacer(modifier = Modifier.weight(1f))
            Switch(
                checked = ussdSimCard == SimCard.SIM_ONE,
                onCheckedChange = {
                    if (it) onUssdSimChanged(SimCard.SIM_ONE)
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
                checked = ussdSimCard == SimCard.SIM_TWO,
                onCheckedChange = {
                    if (it) onUssdSimChanged(SimCard.SIM_TWO)
                }
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        CustomButton(
            onClick = onUpdateSettings,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Update")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    SettingsScreenContent(
        paymentSimCards = listOf(SimCard.SIM_ONE),
        ussdSimCard = SimCard.SIM_ONE,
        onPaymentSimChanged = {},
        onUssdSimChanged = {},
        onUpdateSettings = {}
    )
}