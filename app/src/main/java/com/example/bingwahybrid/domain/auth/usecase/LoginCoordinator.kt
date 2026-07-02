package com.example.bingwahybrid.domain.auth.usecase

import android.util.Log
import com.example.bingwahybrid.domain.subscriptions.repository.PaymentRepository
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "LoginCoordinator"

@Singleton
class LoginCoordinator @Inject constructor(
    private val loginUserUseCase: LoginUserUseCase,
    private val paymentRepository: PaymentRepository
) {
    suspend operator fun invoke(email: String, pin: String) {
        try {
            loginUserUseCase(email, pin)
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
