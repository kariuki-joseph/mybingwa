package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.AutoReplyPlaceHolder
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.AutoReplyRepository
import javax.inject.Inject

private const val TAG = "SendAutoReplyMessageUseCase"

class SendAutoReplyMessageUseCase @Inject constructor(
    private val autoReplyRepository: AutoReplyRepository,
    private val sendSmsUseCase: SendSmsUseCase,
) {
    suspend operator fun invoke(transaction: Transaction, autoReplyType: AutoReplyType) {
        val excludedTypes = setOf(TransactionType.SUBSCRIPTION_RENEWAL, TransactionType.AIRTIME_BALANCE_CHECK)

        if (excludedTypes.contains(transaction.type)) {
            return
        }

        try {
            val autoReply = autoReplyRepository.getAutoReplyByType(autoReplyType)
                ?: throw Exception("No auto-reply with type $autoReplyType was found")

            if (autoReply.isActive) {
                val message = AutoReplyPlaceHolder.replacePlaceholders(autoReply.message, transaction)
                Log.d(TAG, "Sending message $message to $${transaction.customer.phone}")
                sendSmsUseCase(transaction.customer.phone, message)
            }
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
        }
    }
}