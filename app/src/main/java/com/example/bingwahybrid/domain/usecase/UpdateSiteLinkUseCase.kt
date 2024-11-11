package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.SiteLinkRepository
import javax.inject.Inject

class UpdateSiteLinkUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository
) {
    suspend operator fun invoke(name: String, phone: String, till: String) {
        siteLinkRepository.updateSiteLink(name, phone, till)
    }
}