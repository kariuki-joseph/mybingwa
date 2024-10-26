package com.example.bingwahybrid.data.models

import com.example.bingwahybrid.data.enums.OfferType
import java.util.UUID

interface Offer {
    val id: UUID
    val name: String
    val ussdCode: String
    val price: Int
    val type: OfferType
    suspend fun updateOffer(name: String, ussdCode: String, price: Int, type: OfferType)
}