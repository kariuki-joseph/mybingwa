package com.onebingwa.app.domain.transactions.usecases

import android.util.Log
import com.onebingwa.app.domain.transactions.engine.DialUssdUseCase
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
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