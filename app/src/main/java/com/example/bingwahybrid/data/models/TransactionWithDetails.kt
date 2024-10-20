package com.example.bingwahybrid.data.models

import androidx.room.Embedded
import androidx.room.Relation
import com.example.bingwahybrid.data.enums.TransactionStatus
import java.util.UUID

data class TransactionWithDetails(
    @Embedded val transaction: TransactionEntity,
    @Relation(
        parentColumn = "customerId",
        entityColumn = "id"
    )
    val customer: CustomerEntity,
    @Relation(
        parentColumn = "offerId",
        entityColumn = "id"
    )
    val offer: OfferEntity?,

): TransactionDetails {

    override val transactionId: UUID
        get() = transaction.id

    override val customerName: String
        get() = customer.name

    override val offerName: String
        get() = offer?.name ?: "Invalid Offer"

    override val price: Int
        get() = transaction.amount

    override val responseMessage: String
        get() = transaction.responseMessage

    override val status: TransactionStatus
        get() = transaction.status

    override val time: Long
        get() = transaction.time
}