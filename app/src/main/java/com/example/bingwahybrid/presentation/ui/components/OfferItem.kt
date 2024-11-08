package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.data.enums.OfferType
import com.example.bingwahybrid.data.model.Offer
import com.example.bingwahybrid.data.local.entity.OfferEntity
import java.util.UUID

@Composable
fun OfferItem(
    offer: Offer,
    onEditClick: (Offer) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(                                                                    
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ){
                Text(
                    text = offer.name,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "KES ${offer.price}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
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
                        .clickable { onEditClick(offer) }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OfferItemPreview() {
    OfferItem(
        offer = OfferEntity(
            id = UUID.randomUUID(),
            name = "1.5GB for 3hrs",
            price = 100,
            ussdCode = "*123*1#",
            type = OfferType.VOICE
        ),
        onEditClick = { /* Preview action */ }
    )
}