package com.example.bingwahybrid.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.data.models.SubscriptionItem
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectSubscriptionScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    subscriptions: List<SubscriptionItem>,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Subscription") },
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
            Text("Choose a subscription plan", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            subscriptions.forEach { subscription ->
                SubscriptionItemComponent(
                    subscription = subscription,
                    onClick = {}
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            ) { Text("Continue") }
        }
    }
}

@Composable
fun SubscriptionItemComponent(subscription: SubscriptionItem, onClick: (SubscriptionItem) -> Unit) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .clickable { onClick(subscription) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(subscription.name, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text("KES ${subscription.price} /-", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(subscription.description, style = MaterialTheme.typography.bodySmall)
        }
    }

}

@Preview(showBackground = true)
@Composable
private fun SelectSubscriptionScreenPreview() {
    val subscriptions = listOf(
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
    SelectSubscriptionScreen(onBackClick = {}, subscriptions = subscriptions)
}