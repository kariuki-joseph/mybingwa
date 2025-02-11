package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.repository.PaymentRepository
import com.example.bingwahybrid.domain.repository.SiteLinkRepository
import com.example.bingwahybrid.domain.usecase.sitelink.SyncSiteLinkOffersUseCase
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "LoginCoordinator"

@Singleton
class LoginCoordinator @Inject constructor(
    private val loginUserUseCase: LoginUserUseCase,
    private val siteLinkRepository: SiteLinkRepository,
    private val paymentRepository: PaymentRepository,
    private val syncSiteLinkOffersUseCase: SyncSiteLinkOffersUseCase
) {
    suspend operator fun invoke(email: String, pin: String) {
        try {
            val authDetails = loginUserUseCase(email, pin)
            val siteLink = authDetails.siteLink
            Log.d(TAG, "siteLink: $siteLink")
            siteLink?.let {
                siteLinkRepository.updateSiteLinkLocal(it)
                syncSiteLinkOffersUseCase(it)
            }
            syncPaymentInformation()
        } catch (e: Exception) {
            throw e
        }
    }

    private suspend fun syncPaymentInformation() {
        try {
            paymentRepository.getAdminSiteLinkNumber()
            paymentRepository.getAdminSubscriptionNumber()
        } catch (e: Exception) {
            Log.d(TAG, e.message, e)
        }
    }
}
