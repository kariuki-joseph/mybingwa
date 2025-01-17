package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.remote.api.response.ApiSiteLink
import com.example.bingwahybrid.domain.model.SiteLink
import java.util.UUID

fun ApiSiteLink.toDomain(): SiteLink {
    return SiteLink(
        id = this.siteLinkId,
        siteName = this.siteName,
        url = this.siteLinkUrl,
        accountType = this.accountType,
        accountNumber = this.accountNumber,
        isActive = this.isActive
    )
}