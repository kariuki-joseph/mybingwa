package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.OfferEntity
import com.example.bingwahybrid.domain.model.Offer

fun Offer.toEntity(): OfferEntity {
    return OfferEntity(
        id = this.id,
        name = this.name,
        price = this.price,
        ussdCode = this.ussdCode,
        type = this.type,
        tag = this.tag,
        isSiteLinked = this.isSiteLinked,
        autoReschedule = this.autoReschedule,
        isActive = this.isActive
    )
}