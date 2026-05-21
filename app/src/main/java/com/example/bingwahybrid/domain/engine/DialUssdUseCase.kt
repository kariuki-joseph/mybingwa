package com.example.bingwahybrid.domain.engine

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.engine.validation.TransactionValidator
import com.example.bingwahybrid.domain.engine.validation.enums.ValidationResult
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import com.example.bingwahybrid.domain.workers.ScheduleTransactionWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private const val TAG = "DialUssdUseCase"

class DialUssdUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val validators: Set<@JvmSuppressWildcards TransactionValidator>,
    private val transactionRepository: TransactionRepository,
    private val updateTransactionUseCase: UpdateTransactionUseCase
) {
    suspend operator fun invoke(
        transaction: Transaction,
        time: Long = System.currentTimeMillis(),
    ) {
        try {
            if (!runValidators(transaction)) {
                Log.w(TAG, "Skipped scheduling ${transaction.id} (status=${transaction.status}): validation failed")
                return
            }

            val delay = maxOf(0, time - System.currentTimeMillis())
            val thirtySeconds = TimeUnit.SECONDS.toMillis(30)

            if (delay in 0..thirtySeconds) {
                Log.d(
                    TAG,
                    "Queueing ${transaction.id} immediately (delay=${delay}ms, status=${transaction.status})",
                )
                transactionRepository.addLiveTransaction(transaction)
                if (!transactionRepository.ongoingTransactions.add(transaction.id)) {
                    Log.d(TAG, "Already ongoing, not re-queueing ${transaction.id}")
                    return
                }
                transactionRepository.transactionQueue.add(transaction)

                if (!UssdDialerService.isRunning) {
                    val intent = Intent(context, UssdDialerService::class.java)
                    ContextCompat.startForegroundService(context, intent)
                }
            } else {
                Log.d(
                    TAG,
                    "Scheduling ScheduleTransactionWorker for ${transaction.id} in ${delay}ms " +
                        "(uniqueWork=${transaction.id}, status=${transaction.status})",
                )
                val inputData = Data.Builder()
                    .putString(ScheduleTransactionWorker.TRANSACTION_ID, transaction.id.toString())
                    .build()

                val workRequest =
                    OneTimeWorkRequestBuilder<ScheduleTransactionWorker>().setInputData(inputData)
                        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                        .addTag(transaction.id.toString()).build()

                WorkManager.getInstance(context).enqueueUniqueWork(
                    transaction.id.toString(), ExistingWorkPolicy.REPLACE, workRequest
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule ${transaction.id}: ${e.message}", e)
        }
    }

    private suspend fun runValidators(transaction: Transaction): Boolean {
        for (validator in validators) {
            when (val result = validator.validate(transaction)) {
                is ValidationResult.Failure -> {
                    updateTransactionUseCase(
                        transaction.copy(
                            status = result.status,
                            responseMessage = result.message
                        )
                    )

                    return false
                }

                is ValidationResult.Success -> continue
            }
        }
        return true
    }
}
