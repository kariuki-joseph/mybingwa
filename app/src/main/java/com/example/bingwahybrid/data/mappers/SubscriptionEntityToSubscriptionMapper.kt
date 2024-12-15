package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.SubscriptionEntity
import com.example.bingwahybrid.domain.model.Subscription

fun SubscriptionEntity.toDomain(): Subscription {
    return Subscription(
        id = this.id,
        name = this.name,
        price = this.price,
        description = this.description,
        duration = this.duration,
        isSubscribed = this.isSubscribed,
        expiryTime = this.expiryTime
    )
}