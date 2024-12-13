package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.R
import com.example.bingwahybrid.data.enums.SimCard
import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.viewmodel.PrefsViewModel
import java.util.UUID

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
    val agent by viewModel.agent.collectAsState()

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
                onPaymentSimChanged = { sim -> viewModel.onPaymentSimChanged(sim) },
                onUssdSimChanged = { sim -> viewModel.setUssdSimCard(sim) },
                agent = agent,
                onUpdateSettings = {
                    viewModel.updateSettings()
                },
                onEditProfile = {
                    navController.navigate(Route.EditProfile.name)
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
    agent: Agent?,
    onEditProfile: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        agent?.let {
            ProfileScreenContent(
                agent = agent,
                onEditProfile = onEditProfile,
            )
        }
        // **Main Section: Header**
        Text(
            text = "Sim Setup",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // **Main Section: SIM to Receive Payments**
        Text(
            text = "SIM to receive payments",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Settings Item: SIM 1 for Payments
        SettingItem {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.SimCard, contentDescription = "SIM")
                Text(text = "SIM 1", modifier = Modifier.padding(start = 8.dp))
                Spacer(modifier = Modifier.weight(1f))
                Switch(
                    checked = paymentSimCards.contains(SimCard.SIM_ONE),
                    onCheckedChange = { onPaymentSimChanged(SimCard.SIM_ONE) }
                )
            }
        }

        // Settings Item: SIM 2 for Payments
        SettingItem {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.SimCard, contentDescription = "SIM")
                Text(text = "SIM 2", modifier = Modifier.padding(start = 8.dp))
                Spacer(modifier = Modifier.weight(1f))
                Switch(
                    checked = paymentSimCards.contains(SimCard.SIM_TWO),
                    onCheckedChange = { onPaymentSimChanged(SimCard.SIM_TWO) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // **Main Section: Bingwa SIM (USSD SIM)**
        Text(
            text = "Bingwa SIM (To run USSDs)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Settings Item: SIM 1 for USSD
        SettingItem {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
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
        }

        // Settings Item: SIM 2 for USSD
        SettingItem {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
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
        }

        Spacer(modifier = Modifier.weight(1f))

        // **Main Section: Update Settings Button**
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

@Composable
fun SettingItem(
    content: @Composable () -> Unit,
) {
    Card(
        elevation = CardDefaults.cardElevation(0.5.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f) // Slightly transparent
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        content()
    }
}

@Composable
fun ProfileScreenContent(
    agent: Agent,
    onEditProfile: () -> Unit,
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = R.drawable.profile),
            contentDescription = "Profile Picture",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
        )

        Text(
            text = agent.firstName + " " + agent.lastName,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 16.dp)
        )

    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(text = "Edit Profile", style = MaterialTheme.typography.bodyMedium.copy(
        fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline
    ), modifier = Modifier
        .clickable { onEditProfile() }
        .padding(16.dp))
    HorizontalDivider()
    Spacer(modifier = Modifier.height(8.dp))
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    val agent = Agent(
        id = UUID.randomUUID(),
        firstName = "",
        lastName = "",
        phoneNumber = "",
        email = "kariuki.joseph121",
        pin = "0000"
    )
    SettingsScreenContent(
        paymentSimCards = listOf(SimCard.SIM_ONE),
        ussdSimCard = SimCard.SIM_ONE,
        onPaymentSimChanged = {},
        onUssdSimChanged = {},
        onUpdateSettings = {},
        agent = agent,
        onEditProfile = {}
    )
}