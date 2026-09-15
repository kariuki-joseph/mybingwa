package com.onebingwa.app.transactions.infrastructure.mapper

import com.onebingwa.app.transactions.domain.model.TransactionHistoryEntry
import com.onebingwa.app.transactions.infrastructure.entity.TransactionEntity
import com.onebingwa.app.transactions.infrastructure.entity.TransactionHistoryEntity
import java.util.UUID

fun TransactionHistoryEntity.toDomain(): TransactionHistoryEntry {
    return TransactionHistoryEntry.reconstitute(
        id = this.id,
        transactionId = this.transactionId,
        response = this.response,
        status = this.status,
        time = this.time,
    )
}

fun TransactionHistoryEntry.toEntity(): TransactionHistoryEntity {
    return TransactionHistoryEntity(
        id = this.id,
        transactionId = this.transactionId,
        response = this.response,
        status = this.status,
        time = this.time,
    )
}