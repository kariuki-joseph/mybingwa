package com.example.bingwahybrid.domain.sitelink.usecase

import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import com.example.bingwahybrid.domain.sitelink.enums.SiteLinkAccountType
import javax.inject.Inject

class RequestSiteLinkUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository,
) {
    suspend operator fun invoke(siteName: String, accountNumber: String, accountType: SiteLinkAccountType, username: String) {
        siteLinkRepository.createSiteLink(siteName, accountNumber, accountType, username)
    }
}