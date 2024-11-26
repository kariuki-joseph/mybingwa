package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.SiteLink
import com.example.bingwahybrid.domain.model.SiteLinkAccountType
import kotlinx.coroutines.flow.StateFlow

interface SiteLinkRepository {
    val siteLink: StateFlow<SiteLink?>
    suspend fun getSiteLink()
    suspend fun requestSiteLink(siteName: String, accountNumber: String, accountType: SiteLinkAccountType)
    suspend fun updateSiteLink(siteName: String, accountNumber: String, accountType: SiteLinkAccountType)
}