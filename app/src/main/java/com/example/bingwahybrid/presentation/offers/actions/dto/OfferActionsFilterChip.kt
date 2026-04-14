package com.example.bingwahybrid.presentation.offers.actions.dto

import com.example.bingwahybrid.domain.enums.TransactionStatus

sealed class OfferActionsFilterChip(
    val transactionStatus: TransactionStatus,
    val label: String,
    val count: Int,
) {
    class AlreadyRecommended(count: Int) : OfferActionsFilterChip(
        TransactionStatus.FAILED_ALREADY_RECOMMENDED,
        "Already Recommended",
        count,
    )

    class Successful(count: Int) : OfferActionsFilterChip(
        TransactionStatus.SUCCESS,
        "Successful",
        count,
    )

    class Failed(count: Int) : OfferActionsFilterChip(
        TransactionStatus.FAILED,
        "Failed",
        count,
    )

    companion object {
        fun all(
            alreadyRecommendedCount: Int,
            successfulCount: Int,
            failedCount: Int,
        ): List<OfferActionsFilterChip> = listOf(
            AlreadyRecommended(alreadyRecommendedCount),
            Successful(successfulCount),
            Failed(failedCount),
        )
    }
}
