package com.example.bingwahybrid.infrastructure.engagebot.handlers

import android.util.Log
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnInvalidInput
import com.example.bingwahybrid.domain.engagebot.model.EngageBotDefaults
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotRepository
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.usecase.RescheduleTransactionUseCase
import com.example.bingwahybrid.domain.usecase.SendSmsUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

private const val TAG = "ProcessInvalidEngageBotInput"

class OnInvalidInputHandler @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val transactionRepository: TransactionRepository,
    private val engageBotRepository: EngageBotRepository,
    private val sendSmsUseCase: SendSmsUseCase,
    private val rescheduleTransactionUseCase: RescheduleTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase
) : OnInvalidInput {
    override suspend fun onInvalidInput(
        customerId: UUID,
        transactionId: UUID,
        currentAttempt: Int,
        maxAttempts: Int
    ) {
        try {
            val customer = customerRepository.getCustomerByStableId(customerId) ?: return
            val engageBot = engageBotRepository.getEngageBot()
            val invalidInputMessage = engageBot.invalidInputResponse.ifEmpty { EngageBotDefaults.INVALID_INPUT_RESPONSE }

            val message = if (currentAttempt < maxAttempts) {
                "$invalidInputMessage Attempt $currentAttempt of $maxAttempts."
            } else {
                val transaction = transactionRepository.getTransactionById(transactionId) ?: return
                var endMessage = "Session auto-closed. You have exceeded the maximum number of invalid attempts."
                
                val offer = transaction.offer
                if (offer?.autoReschedule == true) {
                    val rescheduleTime = formatTimeToAmPm(offer.autoRescheduleRunTime)
                    endMessage += " Your offer will be processed tomorrow at $rescheduleTime."
                    
                    val time = LocalTime.parse(
                        offer.autoRescheduleRunTime,
                        DateTimeFormatter.ofPattern("HH:mm")
                    )
                    
                    val rescheduleDateTime = LocalDateTime.of(LocalDate.now().plusDays(1), time)
                    val rescheduleMillis =
                        rescheduleDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

                    rescheduleTransactionUseCase(
                        transaction,
                        time = rescheduleMillis,
                        reason = "Rescheduled. Maximum invalid attempts on EngageBot. Customer has been recommended this offer today",
                        incrementExternalRetries = false
                    )
                } else {
                    val failedTransaction = transaction.copy(
                        status = TransactionStatus.FAILED_ALREADY_RECOMMENDED,
                        responseMessage = "Failed: Maximum invalid attempts exceeded on EngageBot. Customer has been recommended this offer today"
                    )
                    updateTransactionUseCase(failedTransaction)
                }
                
                endMessage
            }

            sendSmsUseCase(
                receiverPhone = customer.phone,
                message = message
            )
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
        }
    }

    private fun formatTimeToAmPm(timeString: String): String {
        return try {
            val inputFormatter = DateTimeFormatter.ofPattern("HH:mm")
            val outputFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
            LocalTime.parse(timeString, inputFormatter).format(outputFormatter)
        } catch (e: Exception) {
            Log.e(TAG, "Error formatting time: ${e.message}")
            timeString
        }
    }
}