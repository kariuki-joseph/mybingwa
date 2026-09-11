package com.onebingwa.app.offers.infrastructure.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.onebingwa.app.domain.enums.OfferSettingKey
import java.util.UUID

@Entity(
    tableName = "offer_settings",
    foreignKeys = [
        ForeignKey(
            entity = OfferEntity::class,
            parentColumns = ["namespace", "id"],
            childColumns = ["namespace", "offerId"],
            onDelete = ForeignKey.Companion.CASCADE
        )
    ],
    indices = [
        Index(value = ["namespace", "offerId", "key"], unique = true)
    ]
)
data class OfferSettingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(defaultValue = "''")
    val namespace: String = "",
    val offerId: UUID,
    val key: OfferSettingKey,
    val value: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)
