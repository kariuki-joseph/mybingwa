package com.example.bingwahybrid.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation
import com.example.bingwahybrid.data.offers.entity.OfferEntity

data class TransactionHistoryWithOffer(
    @Embedded val history: TransactionHistoryEntity,
    @Relation(
        parentColumn = "offerId",
        entityColumn = "id",
    )
    val offer: OfferEntity?,
)
