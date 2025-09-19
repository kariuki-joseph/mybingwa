package com.example.bingwahybrid.data.offers.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bingwahybrid.domain.offers.enums.OfferTag
import com.example.bingwahybrid.domain.offers.enums.OfferType
import java.util.UUID

@Entity(tableName = "offers")
data class OfferEntity(
    @PrimaryKey val id: UUID,
    var name: String,
    var ussdCode: String,
    var price: Int,

    @ColumnInfo(defaultValue = "VOICE")
    var type: OfferType,

    val tag: OfferTag? = null,


    @ColumnInfo(defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(defaultValue = "NULL")
    val autoReschedule: Boolean?,

    @ColumnInfo(defaultValue = "NULL")
    val autoRescheduleRunTime: String?,

    @ColumnInfo(defaultValue = "NULL")
    val autoRetryConnectionProblems: Boolean?,

    @ColumnInfo(defaultValue = "NULL")
    val autoRetry: Boolean?,

    @ColumnInfo(defaultValue = "NULL")
    val numberOfRetries: Int?,

    @ColumnInfo(defaultValue = "NULL")
    val retryIntervalMins: Int?,

    @ColumnInfo(defaultValue = "NULL")
    val ussdTimeoutMillis: Long?,
)