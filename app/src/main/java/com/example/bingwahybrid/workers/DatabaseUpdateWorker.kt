package com.example.bingwahybrid.workers
import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.di.WorkerEntryPoint
import com.example.bingwahybrid.utils.Constants
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

private const val TAG = "DatabaseUpdateWorker"

class DatabaseUpdateWorker(
    context: Context,
    workerParams: WorkerParameters,
): CoroutineWorker(context, workerParams) {

    private var transactionRepository: TransactionRepository

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        transactionRepository = entryPoint.transactionRepository()
    }

    override suspend fun doWork(): Result {
        val transactionId = inputData.getString(Constants.KEY_TRANSACTION_ID) ?: ""
        val success = inputData.getBoolean(Constants.KEY_USSD_SUCCESS, false)
        val ussdResponse = inputData.getString(Constants.KEY_USSD_RESPONSE) ?: ""

        return withContext(Dispatchers.IO){
            try{
                val status = if(success) TransactionStatus.SUCCESS else TransactionStatus.FAILED
                transactionRepository.updateTransactionStatus(UUID.fromString(transactionId), status)
                transactionRepository.updateTransactionResponse(UUID.fromString(transactionId), ussdResponse)
                Log.d(TAG, "Successfully updated transactionId: $transactionId to status $status")
                Result.success()
            } catch (throwable: Throwable){
                Log.e(TAG, "failed to update transaction status", throwable)
                Result.failure()
            }
        }
    }
}