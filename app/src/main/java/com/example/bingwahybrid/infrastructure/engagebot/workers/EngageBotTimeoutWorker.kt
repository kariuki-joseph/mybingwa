package com.example.bingwahybrid.infrastructure.engagebot.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.domain.engagebot.enums.SessionTerminationReason
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotSessionRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
    private val sessionRepository: EngageBotSessionRepository

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        transactionRepository = entryPoint.transactionRepository()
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

                if (!sessionRepository.hasActiveSession(customerId)) {
                    return@withContext Result.success()
                }

                sessionRepository.endSession(customerId, SessionTerminationReason.TIMEOUT)

                Result.success()
            } catch (e: Exception) {
                Log.e(TAG, "Error in EngageBotTimeoutWorker: ${e.message}", e)
                Result.failure()
            }
        }
    }
}
