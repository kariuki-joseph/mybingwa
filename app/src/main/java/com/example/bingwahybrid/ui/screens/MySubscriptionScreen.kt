package com.example.bingwahybrid.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.data.models.SubscriptionItem
import com.example.bingwahybrid.ui.components.SubscriptionItemComponent
import com.example.bingwahybrid.ui.navigation.Route
import com.example.bingwahybrid.utils.NavigationManager
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MySubscriptionScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
) {
    val subscriptions: List<SubscriptionItem> = listOf(
        SubscriptionItem(
            id = UUID.randomUUID(),
            name = "Daily Plan",
            description = "",
            price = 100
        ),
        SubscriptionItem(
            id = UUID.randomUUID(),
            name = "Weekly Plan",
            description = "Save KES 300/-",
            price = 200
        ),
        SubscriptionItem(
            id = UUID.randomUUID(),
            name = "Monthly Plan",
            description = "Save KES 900/-",
            price = 300
        )
    )

    val hasPlan by remember { mutableStateOf(false) }
    val activePlan = subscriptions.first()
    val otherPlans = subscriptions.drop(1)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (hasPlan) "My Subscription" else "Select Subscription Plan"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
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
            if (hasPlan) {
                Text("Your current plan", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(16.dp))
            }

            SubscriptionItemComponent(
                subscription = activePlan,
                onClick = {},
                isActive = true
            )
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
                    onClick = {}
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    NavigationManager.to(Route.PaymentScreen.name)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (hasPlan) "Change Plan" else "Continue"
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MySubscriptionScreenPreview() {
    MySubscriptionScreen(onBackClick = {})
}