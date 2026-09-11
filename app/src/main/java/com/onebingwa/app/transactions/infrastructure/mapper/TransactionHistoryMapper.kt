package com.onebingwa.app.transactions.infrastructure.mapper

import com.onebingwa.app.transactions.infrastructure.entity.TransactionHistoryEntity
import com.onebingwa.app.transactions.infrastructure.entity.TransactionHistoryWithOffer
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.TransactionHistoryEntry
import com.onebingwa.app.offers.domain.model.Offer
import java.util.UUID

fun TransactionHistoryWithOffer.toDomain(): TransactionHistoryEntry =
    history.toDomain(
        offers.firstOrNull { it.namespace == history.offerNamespace.orEmpty() }?.toDomain(),
    )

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
        offerNamespace = offer?.namespace,
        offerId = offer?.id,
        response = response,
        time = time,
        status = status,
    )