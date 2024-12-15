package com.example.bingwahybrid.domain.services

import com.example.bingwahybrid.domain.exception.InvalidMessageFormatException
import com.example.bingwahybrid.domain.exception.InvalidSenderException
import com.example.bingwahybrid.domain.exception.InvalidSubscriptionId
import com.example.bingwahybrid.domain.services.interfaces.MessageValidator

class DefaultMessageValidator : MessageValidator {
    override fun validate(sender: String, subscriptionId: Int, message: String) {
        checkValidSender(sender)
        checkValidSubscriptionId(subscriptionId)
        checkValidMessage(message)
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