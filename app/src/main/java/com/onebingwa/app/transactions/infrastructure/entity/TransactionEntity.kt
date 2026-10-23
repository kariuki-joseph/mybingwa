package com.onebingwa.app.transactions.infrastructure.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.onebingwa.app.customers.infrastructure.entity.CustomerEntity
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import java.util.UUID

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["namespace", "offerId"]),
        Index(value = ["customerId"]),
    ],
)
data class TransactionEntity(
    @PrimaryKey
    val id: UUID,
    val namespace: String,
    val offerId: UUID?,
    val customerId: UUID? = null,
    val type: TransactionType,
    val status: TransactionStatus,
    val responseMessage: String,
    val internalRetries: Int,
    val externalRetries: Int,
    val time: Long,
)
