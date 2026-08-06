package com.onebingwa.app.domain.sitelink.usecase

import android.util.Log
import com.onebingwa.app.domain.sitelink.model.SiteLink
import com.onebingwa.app.domain.sitelink.repository.SiteLinkRepository
import javax.inject.Inject

private const val TAG = "UpdateSiteLinkUseCase"

class UpdateSiteLinkUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository,
) {
    suspend operator fun invoke(updatedSiteLink: SiteLink) {
        try {
            siteLinkRepository.updateSiteLink(updatedSiteLink)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            e.printStackTrace()
            throw e
        }
    }
}