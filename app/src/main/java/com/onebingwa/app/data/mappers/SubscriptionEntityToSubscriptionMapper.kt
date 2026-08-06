package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.local.entity.SubscriptionPackageEntity
import com.onebingwa.app.domain.model.SubscriptionPackage

fun SubscriptionPackageEntity.toDomain(): SubscriptionPackage {
    return SubscriptionPackage(
        id = this.id,
        name = this.name,
        price = this.price,
        description = this.description,
        limit = this.limit,
        type = this.type
    )
}