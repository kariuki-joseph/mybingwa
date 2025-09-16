package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.repository.TransactionRepository
import javax.inject.Inject

private const val TAG = "DialPausedTransactionsUseCase"

class DialPausedTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val dialUssdUseCase: DialUssdUseCase,
) {
    suspend operator fun invoke() {
        try {
            transactionRepository.getTransactionsByStatus(TransactionStatus.PAUSED).forEach {
                dialUssdUseCase(it)
            }
        } catch (e: Exception) {
            Log.e(TAG, "dialPausedTransactionUseCase", e)
            throw e
        }
    }
}