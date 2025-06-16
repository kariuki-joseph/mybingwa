package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.OfferSettingEntity
import com.example.bingwahybrid.domain.model.OfferSetting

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