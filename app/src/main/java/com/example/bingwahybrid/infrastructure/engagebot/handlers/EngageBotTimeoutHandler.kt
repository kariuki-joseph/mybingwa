package com.example.bingwahybrid.infrastructure.engagebot.handlers

import android.util.Log
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnEngageBotTimeout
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

private const val TAG = "EngageBotTimeOutHandler"

class EngageBotTimeoutHandler @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val transactionRepository: TransactionRepository,
    private val engageBotRepository: EngageBotRepository,
    private val sendSmsUseCase: SendSmsUseCase,
    private val rescheduleTransactionUseCase: RescheduleTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase
) : OnEngageBotTimeout {
    override suspend fun onSessionTimeout(
        customerId: UUID,
        transactionId: UUID
    ) {
        try {
            val customer = customerRepository.getCustomerByStableId(customerId) ?: return
            val transaction = transactionRepository.getTransactionById(transactionId) ?: return
            val engageBot = engageBotRepository.getEngageBot()
            val timeoutMessage = engageBot.sessionTimeoutResponse.ifEmpty { EngageBotDefaults.SESSION_TIMEOUT_RESPONSE }

            var message = timeoutMessage

            val offer = transaction.offer
            if (offer?.autoReschedule == true) {
                val rescheduleTime = formatTimeToAmPm(offer.autoRescheduleRunTime)
                message += ". Your offer will be processed tomorrow at $rescheduleTime."
            }

            sendSmsUseCase(
                receiverPhone = customer.phone,
                message = message
            )

            if (offer != null && offer.autoReschedule) {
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
                    reason = "Rescheduled. EngageBot session timed out. Customer has already been recommended this offer today",
                    incrementExternalRetries = false
                )
            } else {
                val failedTransaction = transaction.copy(
                    status = TransactionStatus.FAILED_ALREADY_RECOMMENDED,
                    responseMessage = "Failed: EngageBot session timed out. Customer has been recommended this offer today"
                )
                updateTransactionUseCase(failedTransaction)
            }
        } catch (e: Exception) {
            Log.e(TAG, "EngageBotTimeout: ${e.localizedMessage}", e)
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