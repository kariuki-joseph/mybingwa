package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.SubscriptionEntity
import com.example.bingwahybrid.domain.model.Subscription

fun Subscription.toEntity(): SubscriptionEntity {
    return SubscriptionEntity(
        id = this.id,
        name = this.name,
        price = this.price,
        description = this.description,
        duration = this.duration,
        expiryTime = this.expiryTime,
        isSubscribed = this.isSubscribed,
    )
}