package com.example.bingwahybrid.domain.portal

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.statistics.repository.BalanceRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.statistics.repository.StatisticsRepository
import com.example.bingwahybrid.domain.socket.SocketService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "AirtimeRelay"

@Singleton
class AirtimeRelay @Inject constructor(
    private val balanceRepository: BalanceRepository,
    private val statisticsRepository: StatisticsRepository,
    private val settingsRepository: SettingsRepository
) : SocketRelay {
    private var socketService: SocketService? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private fun isPortalActive(): Boolean {
        return settingsRepository.hybridPortalActive.value
    }

    override fun setup(socketService: SocketService) {
        this.socketService = socketService
    }

    override fun registerListeners() {
        socketService?.on("airtime_balance.sync") {
            coroutineScope.launch {
                handleAirtimeBalanceSync()
            }
        }
        socketService?.on("airtime_used.sync") {
            coroutineScope.launch {
                handleAirtimeUsedSync()
            }
        }
    }

    override fun unregisterListeners() {
        socketService?.off("airtime_balance.sync")
        socketService?.off("airtime_used.sync")
    }

    private suspend fun handleAirtimeBalanceSync() {
        if (!isPortalActive()) {
            return
        }

        try {
            val balance = balanceRepository.refreshAirtimeBalance()
            val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

            val response = JSONObject().apply {
                put("device", currentConnectId)
                put("balance", balance)
            }

            socketService?.sendMessage("airtime_balance.sync.ack", response)
        } catch (e: Exception) {
            // use existing balance
            val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

            val response = JSONObject().apply {
                put("device", currentConnectId)
                put("balance", balanceRepository.getAirtimeBalance().value)
            }
            socketService?.sendMessage("airtime_balance.sync.ack", response)
        }
    }

    private suspend fun handleAirtimeUsedSync() {
        if (!isPortalActive()) {
            return
        }

        try {
            val used = statisticsRepository.getAirtimeUsedToday().first()
            val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

            val response = JSONObject().apply {
                put("device", currentConnectId)
                put("used", used)
            }
            socketService?.sendMessage("airtime_used.sync.ack", response)
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing airtime used: ${e.message}", e)
        }
    }
}