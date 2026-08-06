package com.onebingwa.app.domain.usecase

import com.onebingwa.app.domain.sitelink.model.SiteLink
import com.onebingwa.app.domain.sitelink.repository.SiteLinkRepository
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