package com.onebingwa.app.domain.auth.usecase

import android.util.Log
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.auth.repository.AuthRepository
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.security.repository.TokenRepository
import com.onebingwa.app.domain.socket.SocketService
import com.onebingwa.app.domain.app_lifecycle.interfaces.AppControl
import javax.inject.Inject

private const val TAG = "LogoutUserUseCase"

class LogoutUserUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val tokenRepository: TokenRepository,
    private val authRepository: AuthRepository,
    private val socketService: SocketService,
    private val appControl: AppControl
) {
    suspend operator fun invoke() {
        try {
            authRepository.logoutUser()
            settingsRepository.saveSetting(AppSetting.AGENT_ID, "")
            tokenRepository.clearAll()
            socketService.cleanup()
            appControl.stopApp()
        } catch (e: Exception) {
            Log.e(TAG, "logoutUser", e)
            throw e
        }
    }
}