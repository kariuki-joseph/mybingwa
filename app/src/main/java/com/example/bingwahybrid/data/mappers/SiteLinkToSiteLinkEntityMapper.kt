package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.SiteLinkEntity
import com.example.bingwahybrid.domain.model.SiteLink

fun SiteLink.toEntity(): SiteLinkEntity {
    return SiteLinkEntity(
        id = this.id,
        siteName = this.siteName,
        accountType = this.accountType,
        accountNumber = this.accountNumber,
        siteLinkURL = this.url,
        isActive = this.isActive
    )
}