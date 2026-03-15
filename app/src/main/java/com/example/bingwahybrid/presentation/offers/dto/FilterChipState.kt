package com.example.bingwahybrid.presentation.offers.dto

sealed class FilterChipState {
    data object Live : FilterChipState()
    data object All : FilterChipState()
    data object Successful : FilterChipState()
    data object AwaitingCommission : FilterChipState()
    data object Failed : FilterChipState()
    data object Pending : FilterChipState() // For skipped transactions
    data object Unmatched : FilterChipState()
    data object Scheduled : FilterChipState()
    data object EngageBot : FilterChipState()
    data object SiteLink : FilterChipState()
}