package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.enums.LoadingState
import java.text.DecimalFormat

@Composable
fun BalanceStatisticsBox(
    airtimeUsedToday: Double,
    airtimeBalance: String,
    isTransactionsHidden: Boolean,
    isAirtimeHidden: Boolean,
    loadingState: LoadingState = LoadingState.Idle,
    onToggleTransactionsVisibility: () -> Unit,
    onToggleAirtimeVisibility: () -> Unit,
    onRefreshBalance: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val decimalFormat = DecimalFormat("#,##0.00")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.weight(2f))

            /** Transaction Amount Section */
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Airtime Used Today",
                    style = MaterialTheme.typography.labelSmall
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ksh ${decimalFormat.format(airtimeUsedToday)}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.secondary
                        ),
                        modifier = Modifier
                            .then(if (isTransactionsHidden) Modifier.blur(30.dp) else Modifier),
                    )

                    IconButton(
                        onClick = onToggleTransactionsVisibility,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = if (isTransactionsHidden) Icons.Rounded.VisibilityOff else Icons.Outlined.RemoveRedEye,
                            contentDescription = "Toggle Transaction Visibility",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(2f))

            /** Airtime Balance Section */
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Airtime Balance",
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ksh $airtimeBalance",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.secondary
                        ),
                        modifier = Modifier.then(if (isAirtimeHidden) Modifier.blur(30.dp) else Modifier),
                    )
                    IconButton(
                        onClick = onToggleAirtimeVisibility,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = if (isAirtimeHidden) Icons.Rounded.VisibilityOff else Icons.Outlined.RemoveRedEye,
                            contentDescription = "Toggle Airtime Balance Visibility",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            /** Refresh Button */
            IconButton(
                onClick = onRefreshBalance,
                modifier = Modifier,
                enabled = when (loadingState) {
                    is LoadingState.Loading -> false
                    else -> true
                }
            ) {
                when (loadingState) {
                    is LoadingState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    else -> {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh Airtime Balance",
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun BalanceStatisticsBoxPreview() {
    var isTransactionHidden by remember { mutableStateOf(true) }
    var isAirtimeHidden by remember { mutableStateOf(false) }

    BalanceStatisticsBox(
        airtimeUsedToday = 126909.00,
        airtimeBalance = "150,000.00",
        isTransactionsHidden = isTransactionHidden,
        isAirtimeHidden = isAirtimeHidden,
        onToggleTransactionsVisibility = { isTransactionHidden = !isTransactionHidden },
        onToggleAirtimeVisibility = { isAirtimeHidden = !isAirtimeHidden },
        onRefreshBalance = { /* Trigger balance refresh */ }
    )
}
