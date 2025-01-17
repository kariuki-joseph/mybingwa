package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.SiteLinkEntity
import com.example.bingwahybrid.domain.model.SiteLink

fun SiteLinkEntity.toDomain(): SiteLink {
    return SiteLink(
        id = this.id,
        siteName = this.siteName,
        url = this.siteLinkURL,
        accountType = this.accountType,
        accountNumber = this.accountNumber,
        isActive = this.isActive
    )
}