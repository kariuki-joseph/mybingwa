package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.SiteLink
import com.example.bingwahybrid.domain.enums.SiteLinkAccountType
import kotlinx.coroutines.flow.StateFlow

interface SiteLinkRepository {
    val siteLink: StateFlow<SiteLink?>
    suspend fun getSavedSiteLink(): SiteLink?
    suspend fun updateSiteLinkLocal(siteLink: SiteLink)
    suspend fun activateSiteLink()
    suspend fun deactivateSiteLink()
    suspend fun requestSiteLink(siteName: String, accountNumber: String, accountType: SiteLinkAccountType)
    suspend fun updateSiteLinkRemote(siteLink: SiteLink)
    suspend fun deleteSiteLinkRemote(siteLink: SiteLink)
    suspend fun deleteSiteLinkLocal(siteLink: SiteLink)
    suspend fun getSiteLinkOffers(siteLink: SiteLink): List<Offer>
    suspend fun updateSiteLinkOffer(offer: Offer)
    suspend fun addSiteLinkOffer(offer: Offer)
    suspend fun deleteSiteLinkOffer(offer: Offer)
}