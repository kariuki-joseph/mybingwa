package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.model.Subscription
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.ui.components.SubscriptionItemComponent
import com.example.bingwahybrid.presentation.viewmodel.SubscriptionsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MySubscriptionScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController? = null,
    viewModel: SubscriptionsViewModel = hiltViewModel(),
) {
    val subscriptions by viewModel.plans.collectAsState()
    val activePlan by viewModel.activePlan.collectAsState()
    val hasPlan = activePlan != null
    val otherPlans = subscriptions.filter { it.id != activePlan?.id }
    val chosenPlan by viewModel.chosenPlan.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (hasPlan) "My Subscription" else "Select Subscription Plan"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController?.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },

        ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            MySubscriptionScreenContent(
                activePlan = activePlan,
                otherPlans = otherPlans,
                selectedPlan = chosenPlan,
                onSelectPlan = { subscription -> viewModel.setChosenPlan(subscription) },
                onContinue = {
                    chosenPlan?.let {
                        navController?.navigate("payment/${it.id}/${it.price}")
                    }
                }
            )
        }
    }
}

@Composable
fun MySubscriptionScreenContent(
    activePlan: Subscription?,
    otherPlans: List<Subscription>,
    selectedPlan: Subscription?,
    onSelectPlan: (Subscription) -> Unit,
    onContinue: () -> Unit,
) {
    val hasPlan = activePlan != null
    activePlan?.let {
        Text("Your current plan", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))

        SubscriptionItemComponent(
            subscription = it,
            onClick = {},
            isActive = true
        )
    }

    Spacer(modifier = Modifier.height(16.dp))
    if (hasPlan) {
        Text(
            "Would you like to change your plan?",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
    }

    otherPlans.forEach { subscription ->
        SubscriptionItemComponent(
            subscription = subscription,
            onClick = { onSelectPlan(subscription) },
            isActive = selectedPlan?.id == subscription.id
        )
        Spacer(modifier = Modifier.height(16.dp))
    }

    Spacer(modifier = Modifier.height(24.dp))
    Button(
        onClick = onContinue,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = if (hasPlan) "Change Plan" else "Continue"
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MySubscriptionScreenPreview() {
    MySubscriptionScreen()
}