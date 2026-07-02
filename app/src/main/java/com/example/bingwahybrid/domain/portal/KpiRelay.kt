package com.example.bingwahybrid.domain.portal

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.statistics.repository.AgentCommissionRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.domain.portal.events.KpiEvent
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.subscriptions.model.isExpired
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "KpiRelay"

@Singleton
class KpiRelay @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val agentCommissionRepository: AgentCommissionRepository,
    private val settingsRepository: SettingsRepository
) : SocketRelay {
    private var socketService: SocketService? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private fun isPortalActive(): Boolean {
        return settingsRepository.hybridPortalActive.value
    }

    override fun setup(socketService: SocketService) {
        this.socketService = socketService
        startSyncOnChange()
    }

    override fun registerListeners() {
        socketService?.on("kpis.sync") {
            coroutineScope.launch {
                handleKpiSync()
            }
        }
    }

    override fun unregisterListeners() {
        socketService?.off("kpis.sync")
    }

    suspend fun send(event: KpiEvent) {
        when (event) {
            is KpiEvent.Sync -> handleKpiSync()
        }
    }

    private fun startSyncOnChange() {
        combine(
            transactionRepository.getSuccessCount(),
            transactionRepository.getFailedCount()
        ) { success, failed ->
            success to failed
        }
            .distinctUntilChanged()
            .onEach {
                if (isPortalActive()) {
                    Log.d(TAG, "KPI change detected: success=${it.first}, failed=${it.second}")
                    handleKpiSync()
                }
            }
            .launchIn(coroutineScope)
    }

    private suspend fun handleKpiSync() {
        if (!isPortalActive()) {
            return
        }

        val successCount = transactionRepository.getSuccessCount().first()
        val failedCount = transactionRepository.getFailedCount().first()
        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
        Log.d(TAG, "Syncing KPIS: successCount=$successCount, failedCount=$failedCount")

        val plans = subscriptionRepository.getActiveSubscriptions()
        val limitedTokens = plans.filter { it.type == SubscriptionType.LIMITED && !it.isExpired() }
            .sumOf { it.limit }

        val unlimitedTokenExpiry =
            plans.filter { it.type == SubscriptionType.UNLIMITED && !it.isExpired() }
                .maxOfOrNull { it.limit } ?: 0L

        val kpiPayload = JSONObject().apply {
            put("device", currentConnectId)
            put("successCount", successCount)
            put("failedCount", failedCount)
            put("limitedTokens", limitedTokens)
            put("unlimitedTokensExpiry", unlimitedTokenExpiry)
        }

        val payload = JSONObject().apply {
            put("kpis", kpiPayload)
        }

        socketService?.sendMessage("kpis.sync.ack", payload)
    }
}