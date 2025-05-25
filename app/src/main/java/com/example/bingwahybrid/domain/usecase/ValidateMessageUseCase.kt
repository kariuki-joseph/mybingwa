package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.SmsType
import com.example.bingwahybrid.domain.exception.InvalidMessageFormatException
import com.example.bingwahybrid.domain.exception.InvalidSenderException
import com.example.bingwahybrid.domain.exception.InvalidSubscriptionId
import com.example.bingwahybrid.domain.exception.RecommendationExpiredException
import com.example.bingwahybrid.domain.exception.RecommendationTimedOutException
import com.example.bingwahybrid.domain.model.SmsSender
import com.example.bingwahybrid.domain.repository.AuthorizedSenderRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits
import com.example.bingwahybrid.domain.utils.getSmsType
import javax.inject.Inject

private const val TAG = "ValidateMessageUseCase"

class ValidateMessageUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val authorizedSenderRepository: AuthorizedSenderRepository
) {
    suspend operator fun invoke(message: String, sender: String, simSlot: Int) {
        if (sender !== SmsSender.HYBRID_CONNECT) {
            validateEnabledSimCards(simSlot)
            checkValidSender(sender, message)
        }

        validateEnabledSmsTypes(message)
        checkRecommendationTimeoutMessage(message)
        checkRecommendationExpiredMessage(message)
        checkValidMessage(message)
    }

    private suspend fun validateEnabledSmsTypes(message: String) {
        val smsType = getSmsType(message)

        val isAllowed = when (smsType) {
            SmsType.MPESA -> settingsRepository.getSetting(AppSetting.PROCESS_MPESA_MESSAGES)
                .toBoolean()

            SmsType.TILL -> settingsRepository.getSetting(AppSetting.PROCESS_TILL_MESSAGES).toBoolean()
            SmsType.SITE_LINK -> settingsRepository.getSetting(AppSetting.PROCESS_SITE_LINK_MESSAGES)
                .toBoolean()

            SmsType.RECOMMENDATION_TIMEOUT -> true
            SmsType.RECOMMENDATION_EXPIRED -> true
            SmsType.AIRTIME_BALANCE -> true
        }

        val errorMessage = when (smsType) {
            SmsType.MPESA -> "Not allowed to process M-Pesa messages"
            SmsType.TILL -> "Not allowed to process Till messages"
            SmsType.SITE_LINK -> "Not allowed to process SiteLink messages"
            SmsType.RECOMMENDATION_TIMEOUT -> "Not allowed to process recommendation timeout messages"
            SmsType.RECOMMENDATION_EXPIRED -> "Not allowed to process recommendation expired messages"
            SmsType.AIRTIME_BALANCE -> "Not allowed to process Airtime balance transactions"
        }

        if (!isAllowed) {
            throw Exception(errorMessage)
        }
    }

    private fun checkValidMessage(message: String) {
        if (message.contains("MWIRIGI AIRTIME SPOT", ignoreCase = true)) {
            throw Exception("Cannot process Admin Payment message")
        }

        // Updated regex to validate the message format for the three cases
        val regex = Regex(
            pattern = "(^BHSL|received (from \\d{9,12}|Ksh\\d+(\\.\\d{2})?)|Airtime Bal:)",
            options = setOf(RegexOption.IGNORE_CASE)
        )

        if (!regex.containsMatchIn(message)) {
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


    private suspend fun checkValidSender(sender: String, message: String) {
        if (sender.isEmpty()) {
            throw InvalidSenderException("Sender cannot be blank")
        }

        val smsType = getSmsType(message)
        val formattedSender = formatPhoneToTenDigits(sender)

        // SiteLink messages sender validation
        if (smsType == SmsType.SITE_LINK) {
            val siteLinkNumber = settingsRepository.getSetting(AppSetting.ADMIN_SITE_LINK_NUMBER)
            if (formattedSender != siteLinkNumber) {
                throw Exception("App is only allowed to process SiteLink messages from $siteLinkNumber")
            }

            return
        }

        val isStandardSender = sender in setOf(SmsSender.MPESA, SmsSender.SAFARICOM)
        
        val isAuthorizedSender = authorizedSenderRepository.isSenderAuthorized(formattedSender)

        if (!isStandardSender && !isAuthorizedSender) {
            throw InvalidSenderException("Not allowed to process messages from sender $sender")
        }
    }

    private suspend fun validateEnabledSimCards(slot: Int) {
        if (slot < 0) {
            throw InvalidSubscriptionId("Invalid SIM Slot : $slot")
        }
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