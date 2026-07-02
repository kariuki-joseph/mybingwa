package com.example.bingwahybrid.infrastructure.engagebot.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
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
    private val engageBotSessionLifecycle: EngageBotSessionLifecycle

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        transactionRepository = entryPoint.transactionRepository()
        engageBotSessionLifecycle = entryPoint.engageBotSessionLifecycle()
    }

    override suspend fun doWork(): Result {
        val transactionIdString = inputData.getString(TRANSACTION_ID)
            ?: return Result.failure()

        return withContext(Dispatchers.IO) {
            try {
                val transactionId = UUID.fromString(transactionIdString)
                val transaction = transactionRepository.getTransactionById(transactionId)
                    ?: run {
                        Log.w(TAG, "Timeout: transaction $transactionId not found")
                        return@withContext Result.success()
                    }

                if (transaction.status != TransactionStatus.ENGAGE_BOT_ACTIVE) {
                    Log.d(
                        TAG,
                        "Timeout: skipping transaction ${transaction.id} (status=${transaction.status})",
                    )
                    return@withContext Result.success()
                }

                engageBotSessionLifecycle.processSessionTimeout(transaction)

                Result.success()
            } catch (e: Exception) {
                Log.e(TAG, "Error in EngageBotTimeoutWorker: ${e.message}", e)
                Result.failure()
            }
        }
    }
}
