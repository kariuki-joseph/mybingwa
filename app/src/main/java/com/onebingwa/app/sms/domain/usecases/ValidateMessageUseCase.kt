package com.onebingwa.app.sms.domain.usecases

import com.onebingwa.app.sms.domain.enums.SmsType
import com.onebingwa.app.domain.exception.InvalidMessageFormatException
import com.onebingwa.app.domain.exception.InvalidSenderException
import com.onebingwa.app.domain.exception.InvalidSubscriptionId
import com.onebingwa.app.domain.exception.RecommendationExpiredException
import com.onebingwa.app.domain.exception.RecommendationTimedOutException
import com.onebingwa.app.sms.domain.model.SmsSender
import javax.inject.Inject

class ValidateMessageUseCase @Inject constructor() {
    suspend operator fun invoke(message: String, sender: String, simSlot: Int) {
        validateSimSlot(simSlot)
        checkValidSender(sender)
        checkRecommendationTimeoutMessage(message)
        checkRecommendationExpiredMessage(message)
        checkValidMessage(message)
    }

    private fun validateSimSlot(slot: Int) {
        if (slot < 0) {
            throw InvalidSubscriptionId("Invalid SIM Slot : $slot")
        }
    }

    private fun checkValidMessage(message: String) {
        val validTypes = SmsType.entries.toSet()
        if (validTypes.none { it.matches(message) }) {
            throw InvalidMessageFormatException("Invalid message format: $message")
        }
    }

    private fun checkRecommendationTimeoutMessage(message: String) {
        val recommendationTimeoutRegex = Regex(
            pattern = "Recommendation for (\\d{9,12}) timed out",
            options = setOf(RegexOption.IGNORE_CASE)
        )

        val match = recommendationTimeoutRegex.find(message)
        if (match != null) {
            val phoneNumber = match.groupValues[1]
            throw RecommendationTimedOutException(phoneNumber)
        }
    }

    private fun checkRecommendationExpiredMessage(message: String) {
        val recommendationExpiredRegex = Regex(
            pattern = "Recommendation for (\\d{9,12}) expired",
            options = setOf(RegexOption.IGNORE_CASE)
        )
        val match = recommendationExpiredRegex.find(message)
        if (match != null) {
            val phoneNumber = match.groupValues[1]
            throw RecommendationExpiredException(phoneNumber)
        }
    }

    private fun checkValidSender(sender: String) {
        if (sender.isEmpty()) {
            throw InvalidSenderException("Sender cannot be blank")
        }

        val allowedSenders = setOf(
            SmsSender.MPESA,
            SmsSender.SAFARICOM,
            SmsSender.HYBRID_CONNECT,
        )
        if (sender !in allowedSenders) {
            throw InvalidSenderException("Not allowed to process messages from sender $sender")
        }
    }
}
