package com.example.bingwahybrid.presentation.transactions.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.utils.formatTimeAgo
import com.example.bingwahybrid.domain.utils.getColorForTransactionStatus
import com.example.bingwahybrid.domain.utils.getIconForTransactionStatus
import com.example.bingwahybrid.domain.sms.utils.isAlreadyRecommendedResponse
import java.util.UUID

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TransactionItem(
    modifier: Modifier = Modifier,
    transaction: Transaction,
    now: Long,
    selected: Boolean = false,
    selectionMode: Boolean = false,
    onClick: (Transaction) -> Unit,
    onRetry: (Transaction) -> Unit = {},
    onSelectToggle: (Transaction) -> Unit = {},
    onLongPress: (Transaction) -> Unit = {}
) {

    val relativeTime = remember(transaction.time, now) {
        formatTimeAgo(transaction.time, now)
    }

    val backgroundColor = if (selected)
        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
    else
        MaterialTheme.colorScheme.background

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .wrapContentHeight()
            .combinedClickable(
                onClick = {
                    if (selectionMode) {
                        onSelectToggle(transaction)
                    } else {
                        onClick(transaction)
                    }
                },
                onLongClick = {
                    onLongPress(transaction)
                }
            )
            .padding(vertical = 4.dp)
            .background(backgroundColor)
    ) {
        // Icon with optional overlay checkmark
        Column {
            val icon = getIconForTransactionStatus(transaction.status, transaction.responseMessage)
            val iconColor = getColorForTransactionStatus(transaction.status)

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .padding(end = 4.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                IconButton(
                    onClick = {
                        if (!selected && (
                                    (transaction.status == TransactionStatus.FAILED && !isAlreadyRecommendedResponse(
                                        transaction.responseMessage
                                    )) ||
                                            transaction.status == TransactionStatus.PAUSED ||
                                            transaction.status == TransactionStatus.SCHEDULED
                                    )
                        ) {
                            onRetry(transaction)
                        }
                    },
                    modifier = Modifier
                        .matchParentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(24.dp)
                            .padding(2.dp)
                    )
                }
            }
        }

        // Text section
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = transaction.customer.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                )
                Text(
                    text = relativeTime,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.secondary
                    )
                )
            }

            Spacer(modifier = Modifier.height(.5.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = transaction.offer?.name ?: "Unavailable",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    if (transaction.offer?.isVerified == true) {
                        Icon(
                            imageVector = Icons.Outlined.Verified,
                            contentDescription = "Verified Offer",
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = "Ksh. ${transaction.amount}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun TransactionItemPreview() {
    val offer = Offer(
        id = UUID.randomUUID(),
        name = "2GB for 2 Hours and a very long text",
        ussdCode = "*188*2*1*BH*1#",
        price = 30,
        type = OfferType.DATA
    )

    val transaction = Transaction(
        id = UUID.randomUUID(),
        mpesaCode = "TAJKSU7S7BT",
        amount = 20,
        customer = Customer(
            id = 1,  stableId = UUID.randomUUID(), name = "John Doe", phone = "012345678", accountBalance = 200
        ),
        time = System.currentTimeMillis(),
        mpesaMessage = "Confirmed You have received",
        responseMessage = "Request Submitted Successfully",
        status = TransactionStatus.UNMATCHED,
        offer = offer
    )

    TransactionItem(
        transaction = transaction,
        now = System.currentTimeMillis(),
        selected = true,
        selectionMode = true,
        onClick = {},
        onSelectToggle = {},
        onLongPress = {}
    )
}
