package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.domain.enums.OfferType
import com.example.bingwahybrid.data.remote.api.response.OfferRemote
import com.example.bingwahybrid.domain.enums.OfferTag
import com.example.bingwahybrid.domain.model.Offer
import java.util.UUID

fun OfferRemote.toDomain(): Offer {
    return Offer(
        id = UUID.fromString(this.id),
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price,
        type = OfferType.valueOf(this.type),
        tag = this.tag?.takeIf { it.isNotEmpty() }?.let { OfferTag.valueOf(it) },
        isSiteLinked = true
    )
}