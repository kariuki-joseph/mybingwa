package com.onebingwa.app.domain.messaging.usecase

import android.util.Log
import com.onebingwa.app.domain.enums.AutoReplyType
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.model.AutoReplyPlaceHolder
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.settings.repository.AutoReplyRepository
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import javax.inject.Inject

private const val TAG = "SendAutoReplyMessageUseCase"

class SendAutoReplyMessageUseCase @Inject constructor(
    private val autoReplyRepository: AutoReplyRepository,
    private val sendSmsUseCase: SendSmsUseCase,
    private val workerCredentials: WorkerCredentialPort,
) {
    suspend operator fun invoke(transaction: Transaction, autoReplyType: AutoReplyType) {
        if (!workerCredentials.canSendMessages()) {
            return
        }

        val excludedTypes =
            setOf(TransactionType.SUBSCRIPTION_RENEWAL, TransactionType.AIRTIME_BALANCE_CHECK)

        if (excludedTypes.contains(transaction.type)) {
            return
        }

        try {
            // Get all auto replies of the given type
            val autoReplies = autoReplyRepository.getAutoReplies()
                .filter { it.type == autoReplyType && it.isActive }

            if (autoReplies.isEmpty()) {
                return
            }

            // First, look for auto-replies with matching amount
            val matchingAmountReply =
                autoReplies.firstOrNull { it.amount != null && it.amount == transaction.amount }

            // If no amount match, use one without an amount specified
            val selectedReply = matchingAmountReply ?: autoReplies.firstOrNull { it.amount == null }

            if (selectedReply == null) {
                return
            }

            // Send the message
            val message = AutoReplyPlaceHolder.replacePlaceholders(selectedReply.message, transaction)
            Log.d(TAG, "Sending auto-reply: $message")
            sendSmsUseCase(transaction.customer.phone, message)

        } catch (e: Exception) {
            Log.e(TAG, "Error sending auto-reply: ${e.message}")
        }
    }
}

