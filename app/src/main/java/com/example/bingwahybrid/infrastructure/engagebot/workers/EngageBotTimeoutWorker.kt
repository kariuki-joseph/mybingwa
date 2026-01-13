package com.example.bingwahybrid.infrastructure.engagebot.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.domain.engagebot.model.EngageBotDefaults
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotSessionRepository
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.SendSmsUseCase
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

private const val TAG = "EngageBotTimeoutWorker"

class EngageBotTimeoutWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {
    companion object {
        const val TRANSACTION_ID = "transactionId"
    }

    private val transactionRepository: TransactionRepository
    private val customerRepository: CustomerRepository
    private val sendSmsUseCase: SendSmsUseCase
    private val sessionRepository: EngageBotSessionRepository

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        transactionRepository = entryPoint.transactionRepository()
        customerRepository = entryPoint.customerRepository()
        sendSmsUseCase = entryPoint.sendSmsUseCase()
        sessionRepository = entryPoint.engageBotSessionRepository()
    }

    override suspend fun doWork(): Result {
        val transactionIdString = inputData.getString(TRANSACTION_ID)
            ?: return Result.failure()

        return withContext(Dispatchers.IO) {
            try {
                val transactionId = UUID.fromString(transactionIdString)
                val transaction = transactionRepository.getTransactionById(transactionId)
                    ?: return@withContext Result.failure()

                val customer = transaction.customer
                val customerId = customer.stableId ?: return@withContext Result.failure()

                // Check if session is still active
                if (!sessionRepository.hasActiveSession(customerId)) {
                    return@withContext Result.success()
                }

                var message = EngageBotDefaults.SESSION_TIMEOUT_RESPONSE

                val offer = transaction.offer
                if (offer?.autoReschedule == true) {
                    val rescheduleTime = formatTimeToAmPm(offer.autoRescheduleRunTime)
                    message += " Your offer will be processed tomorrow at $rescheduleTime."
                }
                
                sendSmsUseCase(
                    receiverPhone = customer.phone,
                    message = message
                )

                sessionRepository.endSession(customerId, null)
                Result.success()
            } catch (e: Exception) {
                Log.e(TAG, "Error in EngageBotTimeoutWorker: ${e.message}", e)
                Result.failure()
            }
        }
    }

    private fun formatTimeToAmPm(timeString: String): String {
        return try {
            val formatter = DateTimeFormatter.ofPattern("HH:mm")
            val localTime = LocalTime.parse(timeString, formatter)
            val hour = localTime.hour
            val minute = localTime.minute

            val period = if (hour < 12) "AM" else "PM"
            val displayHour = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }

            String.format(Locale.getDefault(), "%d:%02d %s", displayHour, minute, period)
        } catch (e: Exception) {
            Log.e(TAG, "Error formatting time: ${e.message}")
            timeString
        }
    }
}
