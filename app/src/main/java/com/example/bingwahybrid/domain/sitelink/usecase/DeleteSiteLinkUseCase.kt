package com.example.bingwahybrid.domain.sitelink.usecase

import android.util.Log
import com.example.bingwahybrid.domain.sitelink.model.SiteLink
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import javax.inject.Inject

private const val TAG = "DeleteSiteLinkUseCase"
class DeleteSiteLinkUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository,
) {
    suspend operator fun invoke(siteLink: SiteLink) {
        try {
            siteLinkRepository.deleteSiteLinkRemote(siteLink)
            siteLinkRepository.deleteSiteLinkLocal(siteLink)
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
            throw e
        }
    }
}