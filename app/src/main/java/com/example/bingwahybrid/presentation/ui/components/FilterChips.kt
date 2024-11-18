// FilterChips.kt
package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.FilterChip as FilterChip1

@Composable
fun FilterChips(
    selectedChip: FilterChipState,
    onChipSelected: (FilterChipState) -> Unit,
    successCount: Int = 0,
    failedCount: Int = 0,
    unmatchedCount: Int = 0,
) {
    Row(
        modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            FilterChipState.All,
            FilterChipState.Successful(successCount),
            FilterChipState.Failed(failedCount),
            FilterChipState.Unmatched(unmatchedCount)
        ).forEach { chip ->
            // Format the chip label dynamically
            val labelText = when (chip) {
                is FilterChipState.All -> "All"
                is FilterChipState.Successful -> "Successful (${chip.count})"
                is FilterChipState.Failed -> "Failed (${chip.count})"
                is FilterChipState.Unmatched -> "Unmatched (${chip.count})"
            }

            FilterChip1(selected = selectedChip == chip,
                onClick = { onChipSelected(chip) },
                label = { Text(labelText) })
        }
    }
}