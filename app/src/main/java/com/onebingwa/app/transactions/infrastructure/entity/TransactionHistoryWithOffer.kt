package com.onebingwa.app.transactions.infrastructure.entity

import androidx.room.Embedded
import androidx.room.Relation
import com.onebingwa.app.offers.infrastructure.entity.OfferEntity

data class TransactionHistoryWithOffer(
    @Embedded val history: TransactionHistoryEntity,
    @Relation(
        parentColumn = "offerId",
        entityColumn = "id",
    )
    val offers: List<OfferEntity>,
)
