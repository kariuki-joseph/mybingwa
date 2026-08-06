package com.onebingwa.app.data.offers.mappers

import com.onebingwa.app.data.offers.entity.OfferSettingEntity
import com.onebingwa.app.domain.offers.model.OfferSetting

fun OfferSettingEntity.toDomain(): OfferSetting {
    return OfferSetting(
        id = this.id,
        offerId = this.offerId,
        key = this.key,
        value = this.value,
        updatedAt = this.updatedAt
    )
}

fun OfferSetting.toEntity(): OfferSettingEntity {
    return OfferSettingEntity(
        id = this.id,
        offerId = this.offerId,
        key = this.key,
        value = this.value,
        updatedAt = this.updatedAt
    )
} 