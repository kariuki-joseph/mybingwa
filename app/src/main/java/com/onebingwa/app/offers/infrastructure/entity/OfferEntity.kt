package com.onebingwa.app.offers.infrastructure.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import com.onebingwa.app.offers.domain.enums.OfferTag
import com.onebingwa.app.offers.domain.enums.OfferType
import java.util.UUID

@Entity(
    tableName = "offers",
    primaryKeys = ["namespace", "id"],
)
data class OfferEntity(
    val id: UUID,
    @ColumnInfo(defaultValue = "''")
    val namespace: String = "",
    var name: String,
    var ussdCode: String,
    var price: Int,

    @ColumnInfo(defaultValue = "VOICE")
    var type: OfferType,

    val tag: OfferTag? = null,

    @ColumnInfo(defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(defaultValue = "0")
    val isVerified: Boolean = false,

    @ColumnInfo(defaultValue = "0")
    val autoReschedule: Boolean? = false,

    @ColumnInfo(defaultValue = "'00:01'")
    val autoRescheduleRunTime: String? = null,

    @ColumnInfo(defaultValue = "1")
    val autoRetryConnectionProblems: Boolean = true,

    @ColumnInfo(defaultValue = "1")
    val autoRetry: Boolean = true,

    @ColumnInfo(defaultValue = "1")
    val numberOfRetries: Int = 1,

    @ColumnInfo(defaultValue = "2")
    val retryIntervalMins: Int = 2,

    @ColumnInfo(defaultValue = "60000")
    val ussdTimeoutMillis: Long = 60_000L,

    @ColumnInfo(defaultValue = "0")
    val isDirty: Boolean = false,

    @ColumnInfo(defaultValue = "0")
    val strictMode: Boolean = false,

    val completionMessage: String? = null,
)
