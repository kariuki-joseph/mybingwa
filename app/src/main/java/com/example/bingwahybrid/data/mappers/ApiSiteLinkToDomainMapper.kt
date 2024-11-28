package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.remote.api.response.ApiSiteLink
import com.example.bingwahybrid.domain.model.SiteLink
import java.util.UUID

fun ApiSiteLink.toDomain(): SiteLink {
    return SiteLink(
        id = UUID.fromString(this.id),
        siteName = this.siteName,
        url = this.siteLinkURL,
        accountType = this.accountType,
        accountNumber = this.accountNumber
    )
}