package com.example.bingwahybrid.domain.auth.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.domain.app_lifecycle.interfaces.AppControl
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