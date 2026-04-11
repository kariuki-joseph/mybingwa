package com.example.bingwahybrid.presentation.offers.actions.enums

import com.example.bingwahybrid.domain.enums.TransactionStatus

data class OfferActionsUiState(
    val isAddingAction: Boolean = false,
    val isSearching: Boolean = false,
    val searchQuery: String = "",
    val selectedTransactionStatusFilter: TransactionStatus =
        TransactionStatus.FAILED_ALREADY_RECOMMENDED,
)