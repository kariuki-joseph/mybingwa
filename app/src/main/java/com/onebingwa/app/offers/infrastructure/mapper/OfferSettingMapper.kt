package com.onebingwa.app.offers.infrastructure.mapper

import com.onebingwa.app.offers.infrastructure.entity.OfferSettingEntity
import com.onebingwa.app.offers.domain.model.OfferSetting

fun OfferSettingEntity.toDomain(): OfferSetting {
    return OfferSetting(
        id = this.id,
        namespace = this.namespace,
        offerId = this.offerId,
        key = this.key,
        value = this.value,
        updatedAt = this.updatedAt
    )
}

fun OfferSetting.toEntity(): OfferSettingEntity {
    return OfferSettingEntity(
        id = this.id,
        namespace = this.namespace,
        offerId = this.offerId,
        key = this.key,
        value = this.value,
        updatedAt = this.updatedAt
    )
} 