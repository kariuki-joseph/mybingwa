package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.sitelink.model.SiteLink
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import javax.inject.Inject

class ActivateSiteLinkUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository,
) {
    suspend operator fun invoke(isActive: Boolean, siteLink: SiteLink) {
        try {
            if (isActive) {
                siteLinkRepository.activateSiteLink(siteLink)
                siteLinkRepository.updateSiteLinkLocal(siteLink.copy(isActive = true))
            } else {
                siteLinkRepository.deactivateSiteLink(siteLink)
                siteLinkRepository.updateSiteLinkLocal(siteLink.copy(isActive = false))
            }
        } catch (e: Exception) {
            throw e
        }
    }
}