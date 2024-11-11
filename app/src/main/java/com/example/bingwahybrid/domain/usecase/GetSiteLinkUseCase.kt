package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.SiteLink
import com.example.bingwahybrid.domain.repository.SiteLinkRepository
import javax.inject.Inject

class GetSiteLinkUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository
) {
    suspend operator fun invoke(): SiteLink? {
        return siteLinkRepository.getSiteLink()
    }
}