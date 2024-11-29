package com.example.bingwahybrid.domain.usecase

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "LoginCoordinator"

@Singleton
class LoginCoordinator @Inject constructor(
    private val loginUserUseCase: LoginUserUseCase,
    private val updateSiteLinkUseCase: UpdateSiteLinkUseCase,
    private val updateActiveSubscriptionUseCase: UpdateActiveSubscriptionUseCase,
) {
    suspend operator fun invoke(email: String, pin: String) {
        try {
            val authDetails = loginUserUseCase(email, pin)
            val siteLink = authDetails.siteLink
            Log.d(TAG, "siteLink: $siteLink")
            siteLink?.let { updateSiteLinkUseCase(it) }
            updateActiveSubscriptionUseCase()
        } catch (e: Exception) {
            throw e
        }
    }
}
