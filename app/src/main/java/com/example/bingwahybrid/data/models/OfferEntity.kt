package com.example.bingwahybrid.data.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.enums.OfferType

@Entity(tableName = "offers")
data class OfferEntity(
    @PrimaryKey override val id: Int,
    override val name: String,
    override val ussdCode: String,
    override val price: Int,
    override val validity: String,
    @ColumnInfo(defaultValue = "VOICE")
    override val type: OfferType
): Offer