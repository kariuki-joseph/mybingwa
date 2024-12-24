package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.R
import com.example.bingwahybrid.data.enums.OfferType
import com.example.bingwahybrid.domain.model.Offer
import java.util.UUID

@Composable
fun OfferItem(
    offer: Offer,
    onEditClick: (Offer) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .border(
                width = 1.dp,
                color =  colorResource(id = R.color.secondary),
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
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = offer.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colorResource(id = R.color.secondary)
                )

                Text(
                    text = "KES ${offer.price}",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "KES ${offer.ussdCode}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.alignByBaseline()
                )
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    modifier = Modifier
                        .size(42.dp)
                        .padding(8.dp)
                        .alignByBaseline()
                        .clickable { onEditClick(offer) },
                    tint = colorResource(id = R.color.primary)
                )
            }
        }
    }
}}

@Preview(showBackground = true)
@Composable
fun OfferItemPreview() {
    OfferItem(
        offer = Offer(
            id = UUID.randomUUID(),
            name = "1.5GB for 3hrs",
            price = 100,
            ussdCode = "*123*1#",
            type = OfferType.VOICE
        ),
        onEditClick = { /* Preview action */ }
    )
}