package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.model.AuthDetails
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.services.SocketService
import javax.inject.Inject

private const val TAG = "LoginUserUseCase"

class LoginUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository,
    private val socketService: SocketService
) {
    suspend operator fun invoke(email: String, pin: String): AuthDetails {
        try {
            val authDetails = authRepository.loginUser(email, pin)
            authRepository.saveAgent(authDetails.agent)
            settingsRepository.saveAccessToken(authDetails.token)
            settingsRepository.saveSetting(AppSetting.AGENT_ID, authDetails.agent.id.toString())
            socketService.connect()
            return authDetails
        } catch (e: Exception) {
            Log.e(TAG, e.toString())
            e.printStackTrace()
            throw e
        }
    }
}