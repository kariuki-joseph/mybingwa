package com.example.bingwahybrid.infrastructure.engagebot

import android.util.Log
import com.example.bingwahybrid.domain.engagebot.EngageBotService
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotSessionRepository
import com.example.bingwahybrid.domain.usecase.GetOrCreateCustomerUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
private const val TAG = "EngageBotService"

class EngageBotServiceImpl @Inject constructor(
    private val sessionRepository: EngageBotSessionRepository,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase
) : EngageBotService {

    override suspend fun processReply(senderPhone: String, message: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val customer = getOrCreateCustomerUseCase(senderPhone, senderPhone)
                val customerId = customer.stableId ?: return@launch

                val alternativeNumber = extractPhoneNumber(message)
                if (alternativeNumber == null) {
                    sessionRepository.registerInvalidInput(customerId)
                    return@launch
                }

                sessionRepository.onValidAlternativeNumber(customerId, alternativeNumber)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to process engage bot reply: ${e.message}")
            }
        }
    }

    private fun extractPhoneNumber(message: String): String? {
        val regex = Regex("""(?:\+254|0)(?:7\d{2}|1\d)\d{6}""")
        val match = regex.find(message) ?: return null
        var phone = match.value
        if (phone.startsWith("+254")) {
            phone = "0" + phone.takeLast(9)
        }
        return phone
    }
}