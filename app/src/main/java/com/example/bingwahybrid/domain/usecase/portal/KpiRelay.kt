package com.example.bingwahybrid.domain.usecase.portal

import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.model.isExpired
import com.example.bingwahybrid.domain.repository.AgentCommissionRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.services.SocketService
import com.example.bingwahybrid.domain.usecase.portal.events.KpiEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import com.example.bingwahybrid.domain.utils.last7DaysRange

class KpiRelay @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val subscriptionPlanRepository: SubscriptionPlanRepository,
    private val agentCommissionRepository: AgentCommissionRepository,
) : SocketRelay {
    private var socketService: SocketService? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun setup(socketService: SocketService) {
        this.socketService = socketService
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

    private suspend fun handleKpiSync() {
        val successCount = transactionRepository.getSuccessCount().first()
        val failedCount = transactionRepository.getFailedCount().first()

        val plans = subscriptionPlanRepository.getAllPlans()
        val limitedTokens = plans.filter { it.type == SubscriptionType.LIMITED && !it.isExpired() }
            .sumOf { it.limit }

        val unlimitedTokenExpiry =
            plans.filter { it.type == SubscriptionType.UNLIMITED && !it.isExpired() }
                .maxOfOrNull { it.limit } ?: 0L

        val kpiPayload = JSONObject().apply {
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