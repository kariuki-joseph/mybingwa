package com.example.bingwahybrid.domain.sitelink.repository

import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.sitelink.enums.SiteLinkAccountType
import com.example.bingwahybrid.domain.sitelink.model.SiteLink
import com.example.bingwahybrid.domain.devices.model.Device
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

interface SiteLinkRepository {
    val siteLink: StateFlow<SiteLink?>
    suspend fun getSavedSiteLink(): SiteLink?
    suspend fun getMySiteLink(): SiteLink?
    suspend fun updateSiteLinkLocal(siteLink: SiteLink)
    suspend fun activateSiteLink(siteLink: SiteLink)
    suspend fun deactivateSiteLink(siteLink: SiteLink)
    suspend fun createSiteLink(siteName: String, accountNumber: String, accountType: SiteLinkAccountType, username: String)
    suspend fun updateSiteLinkRemote(siteLink: SiteLink)
    suspend fun deleteSiteLinkRemote(siteLink: SiteLink)
    suspend fun deleteSiteLinkLocal(siteLink: SiteLink)
    suspend fun getSiteLinkOffers(siteLink: SiteLink): List<Offer>
    suspend fun updateSiteLinkOffer(offer: Offer)
    suspend fun addSiteLinkOffer(offer: Offer)
    suspend fun deleteSiteLinkOffer(offer: Offer)
    suspend fun checkUsernameAvailability(username: String): Boolean
    suspend fun updateOfferRelayDevice(offerId: UUID, deviceId: String?)
    suspend fun getMyDevices(): List<Device>
}