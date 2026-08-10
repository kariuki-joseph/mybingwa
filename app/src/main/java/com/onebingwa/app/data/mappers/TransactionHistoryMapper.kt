package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.local.entity.TransactionHistoryEntity
import com.onebingwa.app.data.local.entity.TransactionHistoryWithOffer
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.model.TransactionHistoryEntry
import com.onebingwa.app.offers.domain.model.Offer
import java.util.UUID

fun TransactionHistoryWithOffer.toDomain(): TransactionHistoryEntry =
    history.toDomain(offer?.toDomain())

fun TransactionHistoryEntity.toDomain(offer: Offer? = null): TransactionHistoryEntry =
    TransactionHistoryEntry(
        id = id,
        transactionId = transactionId,
        response = response,
        time = time,
        status = status,
        offer = offer,
    )

fun TransactionHistoryEntry.toEntity(): TransactionHistoryEntity =
    TransactionHistoryEntity(
        id = id,
        transactionId = transactionId,
        offerId = offer?.id,
        response = response,
        time = time,
        status = status,
    )