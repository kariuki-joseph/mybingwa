package com.example.bingwahybrid.data.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.enums.OfferType
import java.util.UUID

@Entity(tableName = "offers")
data class OfferEntity(
    @PrimaryKey override val id: UUID,
    override val name: String,
    override val ussdCode: String,
    override val price: Int,
    @ColumnInfo(defaultValue = "VOICE")
    override val type: OfferType
): Offer