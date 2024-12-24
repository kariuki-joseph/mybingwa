package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bingwahybrid.R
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
            .clickable { onClick(subscription) }
            .border(
                width = 2.dp,
                color = if (isActive) MaterialTheme.colorScheme.secondary else Color.Transparent,
                shape = MaterialTheme.shapes.medium
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .height(104.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFF0F1FF), // Start color
                            Color(0xFFFFF6F3)  // End color
                        ),
                        startX = Float.POSITIVE_INFINITY,
                        endX = 0f
                    )
                )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.crone),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = subscription.name,
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.W500
                        ),
                        color = colorResource(id = R.color.primary),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("KES ${subscription.price} /-",
                    style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W600
                    ),
                    color = Color(0xFF1C1C1C) ,)
                Spacer(modifier = Modifier.height(8.dp))
                Text(subscription.description,
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.W400
                    ),
                    color = Color(0xFF1C1C1C) ,)
            }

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