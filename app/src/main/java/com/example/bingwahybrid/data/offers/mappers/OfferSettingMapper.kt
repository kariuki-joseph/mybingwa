package com.example.bingwahybrid.data.offers.mappers

import com.example.bingwahybrid.data.offers.entity.OfferSettingEntity
import com.example.bingwahybrid.domain.offers.model.OfferSetting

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