package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.OfferEntity
import com.example.bingwahybrid.domain.model.Offer

fun OfferEntity.toDomain(): Offer {
    return Offer(
        id = this.id,
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price,
        type = this.type,
        tag = this.tag,
        isSiteLinked = this.isSiteLinked,
        autoReschedule = this.autoReschedule,
        isActive = this.isActive
    )
}