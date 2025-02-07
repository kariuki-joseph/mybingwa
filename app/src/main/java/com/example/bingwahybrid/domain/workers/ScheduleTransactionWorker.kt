package com.example.bingwahybrid.domain.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

private const val TAG = "ScheduleTransactionWorker"
class ScheduleTransactionWorker(
    context: Context,
    workerParams: WorkerParameters,
): CoroutineWorker(context, workerParams) {
    companion object {
        const val TRANSACTION_ID = "transactionId"
    }

    private val transactionRepository: TransactionRepository
    private val dialUssdUseCase: DialUssdUseCase
    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        transactionRepository = entryPoint.transactionRepository()
        dialUssdUseCase = entryPoint.dialUssdUseCase()
    }

    override suspend fun doWork(): Result {
        val transactionId = inputData.getString(TRANSACTION_ID)

        return if (transactionId != null) {
            withContext(Dispatchers.IO) {
                val transaction = transactionRepository.getTransactionById(UUID.fromString(transactionId))
                if(transaction != null){
                    dialUssdUseCase(transaction)
                    Result.success()
                } else {
                    Log.d(TAG, "Transaction seems to have been deleted")
                    Result.failure()
                }
            }
        } else {
            Result.failure()
        }
    }
}