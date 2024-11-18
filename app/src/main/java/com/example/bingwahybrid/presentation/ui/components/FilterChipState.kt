package com.example.bingwahybrid.presentation.ui.components

sealed class FilterChipState {
    data object All : FilterChipState() // No count for "All"
    data class Successful(val count: Int) : FilterChipState()
    data class Failed(val count: Int) : FilterChipState()
    data class Unmatched(val count: Int) : FilterChipState()
}
