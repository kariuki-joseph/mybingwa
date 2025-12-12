package com.example.bingwahybrid.domain.auth.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import javax.inject.Inject

private const val TAG = "VerifyOtpUseCase"

class VerifyOtpUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(otp: String) {
        try {
            val agent = authRepository.verifyOtp(otp)
            authRepository.saveAgent(agent)
            settingsRepository.saveSetting(AppSetting.AGENT_ID, agent.id.toString())

        } catch (e: Exception) {
            Log.e(TAG, "verifyOtpUseCase", e)
            throw e
        }

    }
}