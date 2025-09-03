package com.example.bingwahybrid.domain.sitelink.usecase

import com.example.bingwahybrid.domain.sitelink.model.SiteLink
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import javax.inject.Inject

class GetSiteLinkUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository,
) {
    suspend operator fun invoke(): SiteLink? {
        val onlineSiteLink = siteLinkRepository.getMySiteLink()
        return onlineSiteLink
    }
}