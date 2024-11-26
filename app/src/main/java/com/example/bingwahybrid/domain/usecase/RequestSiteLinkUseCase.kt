package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.SiteLinkAccountType
import com.example.bingwahybrid.domain.repository.SiteLinkRepository
import javax.inject.Inject

class RequestSiteLinkUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository,
) {
    suspend operator fun invoke(siteName: String, accountNumber: String, accountType: SiteLinkAccountType) {
        siteLinkRepository.requestSiteLink(siteName, accountNumber, accountType)
    }
}