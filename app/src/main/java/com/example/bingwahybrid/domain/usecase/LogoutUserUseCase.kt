package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.PrefsRepository
import javax.inject.Inject

private const val TAG = "LogoutUserUseCase"

class LogoutUserUseCase @Inject constructor(
    private val prefsRepository: PrefsRepository,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke() {
        try {
            val agentId = prefsRepository.getSetting(AppSetting.AGENT_ID)
            val agent = authRepository.fetchAgent()
            authRepository.logoutUser(agent)
            prefsRepository.saveSetting(AppSetting.AGENT_ID, "")
        } catch (e: Exception) {
            Log.e(TAG, "logoutUser", e)
            throw e
        }
    }
}