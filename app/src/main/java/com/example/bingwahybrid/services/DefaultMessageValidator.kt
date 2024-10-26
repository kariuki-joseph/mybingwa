package com.example.bingwahybrid.services

import com.example.bingwahybrid.exceptions.InvalidMessageFormatException
import com.example.bingwahybrid.exceptions.InvalidSenderException
import com.example.bingwahybrid.exceptions.InvalidSubscriptionId
import com.example.bingwahybrid.services.interfaces.MessageValidator

class DefaultMessageValidator : MessageValidator {
    override fun validate(sender: String, subscriptionId: Int, message: String) {
        checkValidSender(sender)
        checkValidSubscriptionId(subscriptionId)
        checkValidMessage(message)
    }

    private fun checkValidMessage(message: String) {
        val regex = "\\w{10} Confirmed.You have received".toRegex()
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