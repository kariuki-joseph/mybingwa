package com.onebingwa.app.domain.sitelink.usecase

import com.onebingwa.app.domain.sitelink.model.SiteLink
import com.onebingwa.app.domain.sitelink.repository.SiteLinkRepository
import javax.inject.Inject

class GetSiteLinkUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository,
) {
    suspend operator fun invoke(): SiteLink? {
        val onlineSiteLink = siteLinkRepository.getMySiteLink()
        return onlineSiteLink
    }
}