package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.model.Subscription
import com.example.bingwahybrid.data.local.entity.SubscriptionEntity
import java.util.UUID

@Composable
fun SubscriptionItemComponent(
    subscription: Subscription,
    onClick: (Subscription) -> Unit,
    isActive: Boolean = false,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val lighterPrimaryColor = primaryColor.copy(alpha = 0.5f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(subscription) },
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) lighterPrimaryColor else MaterialTheme.colorScheme.surfaceVariant // Use surfaceVariant for contrast
        )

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

@Preview
@Composable
private fun SubscriptionItemComponentPreview() {
    SubscriptionItemComponent(
        subscription = Subscription(
            id = UUID.randomUUID(),
            name = "Weekly Plan",
            price = 1000,
            duration = (10*60*10),
            description = "Save KES 10/-"
        ),
        onClick = {},
    )

}