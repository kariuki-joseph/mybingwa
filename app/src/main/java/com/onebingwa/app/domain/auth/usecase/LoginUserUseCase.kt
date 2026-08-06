package com.onebingwa.app.domain.auth.usecase

import android.util.Log
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.auth.models.AuthDetails
import com.onebingwa.app.domain.auth.repository.AuthRepository
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.security.repository.TokenRepository
import com.onebingwa.app.domain.services.ConnectIdScheduler
import com.onebingwa.app.domain.socket.SocketService
import com.onebingwa.app.infrastructure.messaging.FcmTokenRegistrationHelper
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