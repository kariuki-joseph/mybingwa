package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.TransactionHistoryEntity
import com.example.bingwahybrid.data.local.entity.TransactionHistoryWithOffer
import com.example.bingwahybrid.data.offers.mappers.toDomain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.TransactionHistoryEntry
import com.example.bingwahybrid.domain.offers.model.Offer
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

fun newTransactionHistoryEntity(
    transactionId: UUID,
    offerId: UUID?,
    response: String,
    time: Long,
    status: TransactionStatus,
): TransactionHistoryEntity =
    TransactionHistoryEntity(
        id = UUID.randomUUID(),
        transactionId = transactionId,
        offerId = offerId,
        response = response.trim(),
        time = time,
        status = status,
    )
