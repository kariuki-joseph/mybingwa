package com.example.bingwahybrid.workers

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.utils.Constants
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

private const val TAG = "DatabaseUpdateWorker"

@HiltWorker
class DatabaseUpdateWorker @AssistedInject constructor (
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val transactionRepository: TransactionRepository
): CoroutineWorker(context, workerParams) {
    override suspend fun doWork(): Result {
        val transactionId = inputData.getString(Constants.KEY_TRANSACTION_ID) ?: ""

        val success = inputData.getBoolean(Constants.KEY_USSD_SUCCESS, false)

        return withContext(Dispatchers.IO){
            try{
                val status = if(success) TransactionStatus.SUCCESS else TransactionStatus.FAILED
                transactionRepository.updateTransactionStatus(UUID.fromString(transactionId), status)
                Log.d(TAG, "Successfully updated transactionId: $transactionId to status $status")
                Result.success()
            } catch (throwable: Throwable){
                Log.e(TAG, "failed to update transaction status", throwable)
                Result.failure()
            }
        }
    }
}