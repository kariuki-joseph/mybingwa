package com.example.bingwahybrid.infrastructure.engagebot.handlers

import android.util.Log
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnInvalidInput
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.usecase.SendSmsUseCase
import java.util.UUID
import javax.inject.Inject

private const val TAG = "ProcessInvalidEngageBotInput"

class OnInvalidInputHandler @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val sendSmsUseCase: SendSmsUseCase
) : OnInvalidInput {
    override suspend fun onInvalidInput(
        customerId: UUID,
        transactionId: UUID,
        currentAttempt: Int,
        maxAttempts: Int
    ) {
        try {
            val customer = customerRepository.getCustomerByStableId(customerId) ?: return

            val message = if (currentAttempt < maxAttempts) {
                "You have entered an invalid input. Please try again. Attempt $currentAttempt of $maxAttempts."
            } else {
                "Session auto-closed. You have exceeded the maximum number of invalid attempts."
            }

            sendSmsUseCase(
                receiverPhone = customer.phone,
                message = message
            )
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
        }
    }
}