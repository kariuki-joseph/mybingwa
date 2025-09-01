package com.example.bingwahybrid.domain.usecase.portal

import android.util.Log
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.repository.StatisticsRepository
import com.example.bingwahybrid.domain.services.SocketService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

private const val TAG = "AirtimeRelay"

class AirtimeRelay @Inject constructor(
    private val balanceRepository: BalanceRepository,
    private val statisticsRepository: StatisticsRepository
) : SocketRelay {
    private var socketService: SocketService? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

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
        try {
            val balance = balanceRepository.refreshAirtimeBalance()

            val response = JSONObject().apply {
                put("balance", balance)
            }

            socketService?.sendMessage("airtime_balance.sync.ack", response)
        } catch (e: Exception) {
            // use existing balance

            val response = JSONObject().apply {
                put("balance", balanceRepository.getAirtimeBalance().value)
            }
            socketService?.sendMessage("airtime_balance.sync.ack", response)

        }
    }

    private suspend fun handleAirtimeUsedSync() {
        try {
            val used = statisticsRepository.getAirtimeUsedToday().first()
            val response = JSONObject().apply {
                put("used", used)
            }
            socketService?.sendMessage("airtime_used.sync.ack", response)
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing airtime used: ${e.message}", e)
        }
    }
}