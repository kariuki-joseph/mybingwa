package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.offers.entity.OfferEntity
import com.example.bingwahybrid.data.offers.response.ApiOffer
import com.example.bingwahybrid.data.sitelink.response.OfferRemote
import com.example.bingwahybrid.domain.offers.model.Offer
import java.util.UUID

fun OfferEntity.toDomain(): Offer {
    return Offer(
        id = this.id,
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price,
        type = this.type,
        tag = this.tag,
        autoReschedule = this.autoReschedule ?: false,
        autoRescheduleRunTime = this.autoRescheduleRunTime ?: "00:01 AM",
        autoRetryConnectionProblems = this.autoRetryConnectionProblems ?: true,
        autoRetry = this.autoRetry ?: true,
        numberOfRetries = this.numberOfRetries ?: 1,
        retryIntervalMins = this.retryIntervalMins ?: 2,
        ussdTimeoutMillis = this.ussdTimeoutMillis ?: 40_000L,
        isActive = this.isActive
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
        autoReschedule = this.autoReschedule,
        autoRescheduleRunTime = this.autoRescheduleRunTime,
        autoRetryConnectionProblems = this.autoRetryConnectionProblems,
        autoRetry = this.autoRetry,
        numberOfRetries = this.numberOfRetries,
        retryIntervalMins = this.retryIntervalMins,
        ussdTimeoutMillis = this.ussdTimeoutMillis,
        isActive = this.isActive
    )
}

fun ApiOffer.toDomain(): Offer {
    return Offer(
        id = UUID.fromString(this.id),
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price,
        type = this.type,
        tag = this.tag,
        autoReschedule = this.autoReschedule,
        isActive = this.isActive,
        relayDevice = this.relayDevice
    )
}

fun OfferRemote.toDomain(): Offer {
    return Offer(
        id = UUID.fromString(this.id),
        name = this.name,
        ussdCode = this.ussdCode,
        price = this.price,
        type = this.type,
        tag = this.tag,
        autoReschedule = this.autoReschedule,
        isActive = this.isActive,
        relayDevice = this.relayDevice
    )
}
