package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.local.entity.SiteLinkEntity
import com.onebingwa.app.data.sitelink.response.SiteLinkResponse
import com.onebingwa.app.domain.sitelink.model.SiteLink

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

fun SiteLinkEntity.toDomain(): SiteLink {
    return SiteLink(
        id = this.id,
        siteName = this.siteName,
        url = this.siteLinkURL,
        accountType = this.accountType,
        accountNumber = this.accountNumber,
        isActive = this.isActive,
        username = this.username
    )
}

fun SiteLinkResponse.toDomain(): SiteLink {
    return SiteLink(
        id = this.id,
        siteName = this.siteName,
        url = this.siteLinkUrl,
        accountType = this.accountType,
        accountNumber = this.accountNumber,
        isActive = this.isActive,
        username = this.username
    )
}