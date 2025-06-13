package com.example.bingwahybrid.presentation.dto

sealed class FilterChipState {
    data object Live: FilterChipState()
    data object All : FilterChipState() // No count for "All"
    data class Successful(val count: Int) : FilterChipState()
    data class Failed(val count: Int) : FilterChipState()
    data class Pending(val count: Int) : FilterChipState() // For skipped transactions
    data class Unmatched(val count: Int) : FilterChipState()
    data class Scheduled(val count: Int): FilterChipState()
    data class SiteLink(val count: Int) : FilterChipState()
}
