package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.SubscriptionPackageEntity
import com.example.bingwahybrid.domain.model.SubscriptionPackage

fun SubscriptionPackage.toEntity(): SubscriptionPackageEntity {
    return SubscriptionPackageEntity(
        id = this.id,
        name = this.name,
        price = this.price,
        description = this.description,
        limit = this.limit,
        type = this.type,
        updatedAt = this.updatedAt,
    )
}