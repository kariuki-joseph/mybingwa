package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.SiteLinkRepository
import javax.inject.Inject

class RequestSiteLinkUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository
) {
    suspend operator fun invoke(name: String, phone: String, till: String) {
        siteLinkRepository.requestSiteLink(name, phone, till)
    }
}