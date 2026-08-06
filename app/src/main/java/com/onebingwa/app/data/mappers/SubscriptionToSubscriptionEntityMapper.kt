package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.local.entity.SubscriptionPackageEntity
import com.onebingwa.app.domain.model.SubscriptionPackage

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