package com.example.bingwahybrid.presentation.community.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.utils.getIconForOfferType
import com.example.bingwahybrid.presentation.icons.AppIcons
import java.util.UUID

@Composable
fun CommunityOfferItem(
    offer: Offer,
    isDownloading: Boolean = false,
    isLocked: Boolean = false,
    requiresPurchase: Boolean = false,
    onDownloadClick: (Offer) -> Unit,
    onItemClick: (() -> Unit)? = null,
    onNavigateToSubscription: (() -> Unit)? = null,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .then(
                if (onItemClick != null) {
                    Modifier.clickable { onItemClick() }
                } else {
                    Modifier
                }
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Box {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Icon(
                    imageVector = getIconForOfferType(offer.type),
                    contentDescription = "Offer Type",
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = offer.name,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.primary
                                ),
                            )
                            if (offer.isVerified) {
                                Icon(
                                    imageVector = Icons.Outlined.Verified,
                                    contentDescription = "Verified Offer",
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Text(
                            text = "KES ${offer.price}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = offer.ussdCode,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (requiresPurchase) {
                                Icon(
                                    painter = if (isLocked) AppIcons.Lock else AppIcons.LockOpenRight,
                                    contentDescription = if (isLocked) "Locked" else "Unlocked",
                                    modifier = Modifier.size(20.dp),
                                    tint = if (isLocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (requiresPurchase && isLocked && onNavigateToSubscription != null) {
                                        onNavigateToSubscription()
                                    } else {
                                        onDownloadClick(offer)
                                    }
                                },
                                enabled = !isDownloading,
                                modifier = Modifier.size(40.dp)
                            ) {
                                if (isDownloading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Download Offer",
                                        modifier = Modifier.size(24.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CommunityOfferItemPreview() {
    CommunityOfferItem(
        offer = Offer(
            id = UUID.randomUUID(),
            name = "Daily SMS - 5 Bob",
            price = 5,
            ussdCode = "*188#",
            type = OfferType.SMS,
            isVerified = true
        ),
        isDownloading = false,
        isLocked = false,
        requiresPurchase = true,
        onDownloadClick = { }
    )
}
