package com.example.bingwahybrid.infrastructure.engagebot

import android.util.Log
import com.example.bingwahybrid.domain.engagebot.EngageBotService
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotSessionRepository
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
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
        val regex = Regex("""(?:\+254|254|0)[17][\d\s.-]{8,12}""")
        val match = regex.find(message) ?: return null
        val rawPhone = match.value.replace(Regex("[\\s.-]"), "")
        val localPhone = when {
            rawPhone.startsWith("+254") -> "0" + rawPhone.drop(4)
            rawPhone.startsWith("254")  -> "0" + rawPhone.drop(3)
            rawPhone.startsWith("0")    -> rawPhone
            else -> return null
        }
        return if (localPhone.length == 10) localPhone else null
    }

}