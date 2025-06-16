package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.OfferEntity
import com.example.bingwahybrid.data.remote.api.response.OfferRemote
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.enums.OfferTag
import com.example.bingwahybrid.domain.enums.OfferType
import java.util.UUID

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
        isActive = this.isActive,
        rescheduleTime = this.rescheduleTime
    )
}

fun Offer.toEntity(): OfferEntity {
    return OfferEntity(
        id = this.id,
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price,
        type = this.type,
        tag = this.tag,
        isSiteLinked = this.isSiteLinked,
        autoReschedule = this.autoReschedule,
        isActive = this.isActive,
        rescheduleTime = this.rescheduleTime
    )
}

fun OfferRemote.toDomain(): Offer {
    return Offer(
        id = UUID.fromString(this.id),
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price,
        type = OfferType.valueOf(this.type),
        tag = this.tag?.let { OfferTag.valueOf(it) },
    )
} 