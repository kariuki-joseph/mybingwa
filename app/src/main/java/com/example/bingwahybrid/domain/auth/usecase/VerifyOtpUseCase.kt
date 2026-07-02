package com.example.bingwahybrid.domain.auth.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.services.ConnectIdScheduler
import javax.inject.Inject

private const val TAG = "VerifyOtpUseCase"

class VerifyOtpUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val connectIdScheduler: ConnectIdScheduler,
    private val tokenRepository: TokenRepository,
) {
    suspend operator fun invoke(otp: String) {
        try {
            val authToken = authRepository.verifyOtp(otp)
            tokenRepository.saveAccessToken(authToken.accessToken)
            tokenRepository.saveRefreshToken(authToken.refreshToken)
            val agent = authRepository.getMyProfile()
            authRepository.saveAgent(agent)
            settingsRepository.saveSetting(AppSetting.AGENT_ID, agent.id.toString())
            connectIdScheduler.scheduleConnectIdGeneration()
        } catch (e: Exception) {
            Log.e(TAG, "verifyOtpUseCase", e)
            throw e
        }

    }
}