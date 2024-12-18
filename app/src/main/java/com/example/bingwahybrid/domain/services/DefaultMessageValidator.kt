package com.example.bingwahybrid.domain.services

import com.example.bingwahybrid.domain.enums.SmsType
import com.example.bingwahybrid.domain.exception.InvalidMessageFormatException
import com.example.bingwahybrid.domain.exception.InvalidSenderException
import com.example.bingwahybrid.domain.exception.InvalidSubscriptionId
import com.example.bingwahybrid.domain.model.AppSetting
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.services.interfaces.MessageValidator
import com.example.bingwahybrid.domain.utils.checkSmsType

class DefaultMessageValidator(
    private val prefsRepository: PrefsRepository
) : MessageValidator {
    override suspend fun validate(sender: String, subscriptionId: Int, message: String) {
        checkShouldProcessMessage(message)
        checkValidSender(sender)
        checkValidSubscriptionId(subscriptionId)
        checkValidMessage(message)
    }


    private suspend fun checkShouldProcessMessage(message: String){
        val smsType = checkSmsType(message)

        val shouldProcessMpesaMessages = prefsRepository.getSetting(AppSetting.PROCESS_MPESA_MESSAGES.name).toBoolean()
        if(smsType == SmsType.MPESA && !shouldProcessMpesaMessages){
            throw Exception("Not allowed to process M-Pesa messages")
        }

        val shouldProcessTillMessages = prefsRepository.getSetting(AppSetting.PROCESS_TILL_MESSAGES.name).toBoolean()
        if(smsType == SmsType.TILL && !shouldProcessTillMessages){
            throw Exception("Not allowed to process Till messages")
        }

        val shouldProcessSiteLinkMessages = prefsRepository.getSetting(AppSetting.PROCESS_SITE_LINK_MESSAGES.name).toBoolean()
        if(smsType == SmsType.SITE_LINK && !shouldProcessSiteLinkMessages){
            throw Exception("Not allowed to process SiteLink messages")
        }
    }

    private fun checkValidMessage(message: String) {
        // Updated regex to validate the message format for the three cases
        val regex = Regex(
            pattern = "(^BHSL)|((received from \\d{9,12})|(received Ksh\\d+(\\.\\d{2})?))",
            options = setOf(RegexOption.IGNORE_CASE)
        )
        if (regex.find(message) == null) {
            throw InvalidMessageFormatException("Invalid message format: $message")
        }
    }

    private fun checkValidSender(sender: String) {
        if (sender.isEmpty()) {
            throw InvalidSenderException("Invalid sender: $sender")
        }
    }

    private fun checkValidSubscriptionId(subscriptionId: Int) {
        if (subscriptionId < 0) {
            throw InvalidSubscriptionId("Invalid subscription ID: $subscriptionId")
        }
    }
}