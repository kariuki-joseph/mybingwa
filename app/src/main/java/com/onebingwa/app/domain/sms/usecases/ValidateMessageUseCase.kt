package com.onebingwa.app.domain.sms.usecases

import com.onebingwa.app.domain.sms.enums.SmsType
import com.onebingwa.app.domain.exception.InvalidMessageFormatException
import com.onebingwa.app.domain.exception.InvalidSenderException
import com.onebingwa.app.domain.exception.InvalidSubscriptionId
import com.onebingwa.app.domain.exception.RecommendationExpiredException
import com.onebingwa.app.domain.exception.RecommendationTimedOutException
import com.onebingwa.app.domain.sms.model.SmsSender
import com.onebingwa.app.domain.settings.repository.AuthorizedSenderRepository
import com.onebingwa.app.domain.utils.formatPhoneToTenDigits
import javax.inject.Inject

class ValidateMessageUseCase @Inject constructor(
    private val authorizedSenderRepository: AuthorizedSenderRepository,
) {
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

    private suspend fun checkValidSender(sender: String) {
        if (sender.isEmpty()) {
            throw InvalidSenderException("Sender cannot be blank")
        }

        val isStandardSender = sender in setOf(SmsSender.MPESA, SmsSender.SAFARICOM)
        val isAppAuthorizedSenders = sender in setOf(SmsSender.HYBRID_CONNECT, SmsSender.SITELINK)
        val formattedSender = formatPhoneToTenDigits(sender)
        val isAuthorizedSender = authorizedSenderRepository.isSenderAuthorized(formattedSender)

        if (!isStandardSender && !isAuthorizedSender && !isAppAuthorizedSenders) {
            throw InvalidSenderException("Not allowed to process messages from sender $sender")
        }
    }
}
