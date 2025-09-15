package com.example.bingwahybrid.data.offers.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.bingwahybrid.domain.enums.OfferSettingKey
import java.util.UUID

@Entity(
    tableName = "offer_settings",
    foreignKeys = [
        ForeignKey(
            entity = OfferEntity::class,
            parentColumns = ["id"],
            childColumns = ["offerId"],
            onDelete = ForeignKey.Companion.CASCADE
        )
    ],
    indices = [
        Index(value = ["offerId", "key"], unique = true)
    ]
)
data class OfferSettingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val offerId: UUID,
    val key: OfferSettingKey,
    val value: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)