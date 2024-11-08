package com.example.bingwahybrid.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.enums.OfferType
import com.example.bingwahybrid.data.model.Offer
import java.util.UUID

@Entity(tableName = "offers")
data class OfferEntity(
    @PrimaryKey override val id: UUID,
    override var name: String,
    override var ussdCode: String,
    override var price: Int,
    @ColumnInfo(defaultValue = "VOICE")
    override var type: OfferType,
) : Offer {
    override suspend fun updateOffer(name: String, ussdCode: String, price: Int, type: OfferType) {
        this.name = name
        this.ussdCode = ussdCode
        this.price = price
        this.type = type
    }
}