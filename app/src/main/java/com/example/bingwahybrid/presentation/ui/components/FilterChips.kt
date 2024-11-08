// FilterChips.kt
package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.presentation.viewmodel.HomeViewModel
import androidx.compose.material3.FilterChip as FilterChip1

@Composable
fun FilterChips(viewModel: HomeViewModel) {
    val selectedChip = viewModel.selectedChip.collectAsState().value
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf("All", "Successful", "Failed").forEach { chip ->
            FilterChip1(
                selected = selectedChip == chip,
                onClick = { viewModel.onChipSelected(chip) },
                label = { Text(chip) }
            )
        }
    }
}