package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.SiteLinkRepository
import javax.inject.Inject

class ActivateSiteLinkUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository,
) {
    suspend operator fun invoke(isActive: Boolean) {
        try {
            if (isActive) {
                siteLinkRepository.activateSiteLink()
                siteLinkRepository.getSavedSiteLink()?.let {
                    siteLinkRepository.updateSiteLinkLocal(it.copy(isActive = true))
                }
            } else {
                siteLinkRepository.deactivateSiteLink()
                siteLinkRepository.getSavedSiteLink()?.let {
                    siteLinkRepository.updateSiteLinkLocal(it.copy(isActive = false))
                }
            }
        } catch (e: Exception) {
            throw e
        }
    }
}