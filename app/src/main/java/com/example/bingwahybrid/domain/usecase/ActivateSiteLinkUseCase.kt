package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.repository.SiteLinkRepository
import javax.inject.Inject

class ActivateSiteLinkUseCase @Inject constructor(
    private val prefsRepository: PrefsRepository,
    private val siteLinkRepository: SiteLinkRepository
) {
    suspend operator fun invoke(isActive: Boolean) {
        try {
            if (isActive) {
                siteLinkRepository.activateSiteLink()
                prefsRepository.saveSetting(AppSetting.PROCESS_SITE_LINK_MESSAGES, true.toString())
                siteLinkRepository.getSavedSiteLink()?.let {
                    siteLinkRepository.updateSiteLinkLocal(it.copy(isActive = true))
                }
            } else {
                siteLinkRepository.deactivateSiteLink()
                prefsRepository.saveSetting(AppSetting.PROCESS_SITE_LINK_MESSAGES, false.toString())
                siteLinkRepository.getSavedSiteLink()?.let {
                    siteLinkRepository.updateSiteLinkLocal(it.copy(isActive = false))
                }
            }
        } catch (e: Exception) {
            throw e
        }
    }
}