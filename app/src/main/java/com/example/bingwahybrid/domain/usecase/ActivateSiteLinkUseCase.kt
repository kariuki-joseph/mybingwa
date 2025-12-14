package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.sitelink.model.SiteLink
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import javax.inject.Inject

class ActivateSiteLinkUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository,
) {
    suspend operator fun invoke(siteLink: SiteLink, isActive: Boolean) {
        try {
            if (isActive) {
                siteLinkRepository.activateSiteLink(siteLink)
            } else {
                siteLinkRepository.deactivateSiteLink(siteLink)
            }
        } catch (e: Exception) {
            throw e
        }
    }
}