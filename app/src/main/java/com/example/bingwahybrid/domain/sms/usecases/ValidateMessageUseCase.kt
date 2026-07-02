package com.example.bingwahybrid.domain.sms.usecases

import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.sms.enums.SmsType
import com.example.bingwahybrid.domain.exception.InvalidMessageFormatException
import com.example.bingwahybrid.domain.exception.InvalidSenderException
import com.example.bingwahybrid.domain.exception.InvalidSubscriptionId
import com.example.bingwahybrid.domain.exception.RecommendationExpiredException
import com.example.bingwahybrid.domain.exception.RecommendationTimedOutException
import com.example.bingwahybrid.domain.sms.model.SmsSender
import com.example.bingwahybrid.domain.settings.repository.AuthorizedSenderRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits
import com.example.bingwahybrid.domain.sms.utils.getSmsType
import javax.inject.Inject

private const val TAG = "ValidateMessageUseCase"

class ValidateMessageUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val authorizedSenderRepository: AuthorizedSenderRepository,
) {
    suspend operator fun invoke(message: String, sender: String, simSlot: Int) {
        validateEnabledSimCards(simSlot, sender)
        checkValidSender(sender)
        validateEnabledSmsTypes(message)
        checkRecommendationTimeoutMessage(message)
        checkRecommendationExpiredMessage(message)
        checkValidMessage(message)
    }

    private suspend fun validateEnabledSmsTypes(message: String) {
        val smsType = getSmsType(message)

        if (smsType?.settingKey == null) return

        val isAllowed = settingsRepository.getSetting(smsType.settingKey).toBoolean()

        if (!isAllowed) {
            throw Exception(smsType.errorMessage)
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

    private suspend fun validateEnabledSimCards(slot: Int, sender: String) {
        if (slot < 0) {
            throw InvalidSubscriptionId("Invalid SIM Slot : $slot")
        }

        val shouldNotCheckSender = sender in setOf(SmsSender.HYBRID_CONNECT, SmsSender.SITELINK)
        if (shouldNotCheckSender) return

        val allowedSimSlots = mutableSetOf<Int>()
        if (settingsRepository.getSetting(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_1).toBoolean()) {
            allowedSimSlots.add(0)
        }

        if (settingsRepository.getSetting(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_2).toBoolean()) {
            allowedSimSlots.add(1)
        }

        if (!allowedSimSlots.contains(slot)) {
            throw Exception("Not allowed to process messages from SIM ${slot + 1}")
        }
    }
}