package com.example.bingwahybrid.presentation.offers.actions.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.presentation.offers.actions.dto.OfferActionsFilterChip

@Composable
fun OfferActionsFilterChips(
    modifier: Modifier = Modifier,
    filterChips: List<OfferActionsFilterChip>,
    selectedTransactionStatus: TransactionStatus,
    onFilterSelected: (TransactionStatus) -> Unit
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        filterChips.forEach { filterChip ->
            FilterChip(
                selected = filterChip.transactionStatus == selectedTransactionStatus,
                onClick = { onFilterSelected(filterChip.transactionStatus) },
                label = {
                    Text("${filterChip.label} (${filterChip.count})")
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OfferActionsFilterChipsPreview() {
    OfferActionsFilterChips(
        filterChips = OfferActionsFilterChip.all(2, 5, 1),
        selectedTransactionStatus = TransactionStatus.SUCCESS,
        onFilterSelected = {},
    )
}
