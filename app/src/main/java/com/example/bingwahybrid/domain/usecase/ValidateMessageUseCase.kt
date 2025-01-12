package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.SmsType
import com.example.bingwahybrid.domain.exception.InvalidMessageFormatException
import com.example.bingwahybrid.domain.exception.InvalidSenderException
import com.example.bingwahybrid.domain.exception.InvalidSubscriptionId
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.exception.RecommendationTimedOutException
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.utils.getSmsType
import javax.inject.Inject

private const val TAG = "ValidateMessageUseCase"
class ValidateMessageUseCase @Inject constructor(
    private val prefsRepository: PrefsRepository
) {
    suspend operator fun invoke(message: String, sender: String, simSlot: Int){
        Log.d(TAG, "Params to validate: Sender: $sender, Message: $message, SimSlot: $simSlot")
        checkValidSender(sender)
        validateEnabledSimCards(simSlot)
        checkRecommendationTimeoutMessage(message)
        validateEnabledSmsTypes(message)

        checkValidMessage(message)
    }

    private suspend fun validateEnabledSmsTypes(message: String){
        val smsType = getSmsType(message)

        val isAllowed = when(smsType){
            SmsType.MPESA -> prefsRepository.getSetting(AppSetting.PROCESS_MPESA_MESSAGES).toBoolean()
            SmsType.TILL -> prefsRepository.getSetting(AppSetting.PROCESS_TILL_MESSAGES).toBoolean()
            SmsType.SITE_LINK -> prefsRepository.getSetting(AppSetting.PROCESS_SITE_LINK_MESSAGES).toBoolean()
        }

        val errorMessage = when(smsType){
            SmsType.MPESA -> "Not allowed to process M-Pesa messages"
            SmsType.TILL -> "Not allowed to process Till messages"
            SmsType.SITE_LINK -> "Not allowed to process SiteLink messages"
        }

        if(!isAllowed){
            throw Exception(errorMessage)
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


    private fun checkValidSender(sender: String) {
        if (sender.isEmpty()) {
            throw InvalidSenderException("Invalid sender: $sender")
        }
    }

    private suspend fun validateEnabledSimCards(slot: Int) {
        if (slot < 0) {
            throw InvalidSubscriptionId("Invalid SIM Slot : $slot")
        }
        val allowedSimSlots = mutableSetOf<Int>()
        if(prefsRepository.getSetting(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_1).toBoolean()){
            allowedSimSlots.add(0)
        }

        if (prefsRepository.getSetting(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_2).toBoolean()){
            allowedSimSlots.add(1)
        }

        if (!allowedSimSlots.contains(slot)){
            throw Exception("Not allowed to process messages from SIM ${slot+1}")
        }
    }
}