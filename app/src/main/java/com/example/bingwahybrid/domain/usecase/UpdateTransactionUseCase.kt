package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.repository.TransactionRepository
import java.util.UUID
import javax.inject.Inject

private const val TAG = "UpdateTransactionFieldsUseCase"

class UpdateTransactionFieldsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(
        transactionId: UUID,
        transactionStatus: TransactionStatus? = null,
        responseMessage: String? = null,
    ) {
        try {
            transactionRepository.updateTransactionFields(transactionId, transactionStatus, responseMessage)
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
        }
    }
}