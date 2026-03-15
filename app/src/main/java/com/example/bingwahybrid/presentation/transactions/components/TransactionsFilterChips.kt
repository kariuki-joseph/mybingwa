package com.example.bingwahybrid.presentation.transactions.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.presentation.offers.dto.FilterChipState

@Composable
fun TransactionsFilterChips(
    selectedChip: FilterChipState,
    onChipSelected: (FilterChipState) -> Unit,
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf(
            FilterChipState.Live,
            FilterChipState.All,
            FilterChipState.Successful,
            FilterChipState.AwaitingCommission,
            FilterChipState.Failed,
            FilterChipState.Pending,
            FilterChipState.Unmatched,
            FilterChipState.Scheduled,
            FilterChipState.SiteLink,
            FilterChipState.EngageBot
        ).forEach { chip ->
            val labelText = when (chip) {
                is FilterChipState.Live -> "Live"
                is FilterChipState.All -> "All"
                is FilterChipState.Successful -> "Successful"
                is FilterChipState.AwaitingCommission -> "Awaiting Commission"
                is FilterChipState.Failed -> "Failed"
                is FilterChipState.Pending -> "Pending"
                is FilterChipState.Unmatched -> "Unmatched"
                is FilterChipState.Scheduled -> "Scheduled"
                is FilterChipState.EngageBot -> "EngageBot"
                is FilterChipState.SiteLink -> "SiteLink"
            }

            FilterChip(
                selected = selectedChip == chip,
                onClick = { onChipSelected(chip) },
                label = {
                    Text(labelText)
                },
                leadingIcon = if (selectedChip == chip) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Done,
                            contentDescription = "Done icon",
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else {
                    null
                },
            )
        }
    }
}

@Preview
@Composable
private fun TransactionsFilterChipsPreview() {
    TransactionsFilterChips(
        selectedChip = FilterChipState.All,
        onChipSelected = {}
    )
}