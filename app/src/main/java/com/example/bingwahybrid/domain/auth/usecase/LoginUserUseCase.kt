package com.example.bingwahybrid.domain.auth.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.auth.models.AuthDetails
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.services.ConnectIdScheduler
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.infrastructure.messaging.FcmTokenRegistrationHelper
import javax.inject.Inject

private const val TAG = "LoginUserUseCase"

class LoginUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository,
    private val tokenRepository: TokenRepository,
    private val socketService: SocketService,
    private val connectIdScheduler: ConnectIdScheduler,
    private val fcmTokenRegistrationHelper: FcmTokenRegistrationHelper
) {
    suspend operator fun invoke(email: String, pin: String): AuthDetails {
        try {
            val authDetails = authRepository.loginUser(email, pin)
            authRepository.saveAgent(authDetails.agent)
            tokenRepository.saveAccessToken(authDetails.token)
            tokenRepository.saveRefreshToken(authDetails.refreshToken)
            settingsRepository.saveSetting(AppSetting.AGENT_ID, authDetails.agent.id.toString())
            socketService.connect()
            connectIdScheduler.scheduleConnectIdGeneration()
            fcmTokenRegistrationHelper.registerFcmToken()
            return authDetails
        } catch (e: Exception) {
            Log.e(TAG, e.toString())
            e.printStackTrace()
            throw e
        }
    }
}