package com.example.bingwahybrid.domain.auth.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.services.SocketService
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import javax.inject.Inject

private const val TAG = "LogoutUserUseCase"

class LogoutUserUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val tokenRepository: TokenRepository,
    private val authRepository: AuthRepository,
    private val siteLinkRepository: SiteLinkRepository,
    private val socketService: SocketService,
    private val appControl: AppControl
) {
    suspend operator fun invoke() {
        try {
            authRepository.logoutUser()
            siteLinkRepository.getSavedSiteLink()?.let { siteLinkRepository.deleteSiteLinkLocal(it) }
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