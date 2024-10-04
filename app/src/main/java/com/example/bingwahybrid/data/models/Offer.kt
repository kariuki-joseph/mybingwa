package com.example.bingwahybrid.data.models

import com.example.bingwahybrid.data.enums.OfferType

interface Offer {
    val id: Int
    val name: String
    val ussdCode: String
    val price: Int
    val validity: String
    val type: OfferType
}