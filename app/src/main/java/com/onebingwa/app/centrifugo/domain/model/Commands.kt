package com.onebingwa.app.centrifugo.domain.model

object Commands {
    const val USSD = "ussd"
    const val USSD_RUN = "ussd.run"
    const val OFFER_RUN = "offer.run"
    const val SEND_MONEY = "send_money"
    const val PROCESS_TRANSACTION = "process_transaction"
    const val SUCCESS_PATTERNS_SYNC = "success_patterns.sync"
    const val OFFERS_SYNC = "offers.sync"
    const val UPDATE_DEVICE_NAME = "update_device_name"
    const val AIRTIME_BALANCE = "airtime.balance"
    const val SMS_SEND = "sms.send"

    /**
     * Commands persisted as backend device-commands. Channel-only publishes
     * (`ussd.run`, `offer.run`, syncs) must not call RPC `command.ack`.
     */
    fun requiresDeliveryAck(command: String?): Boolean {
        if (command.isNullOrBlank()) return false
        return command.equals(SEND_MONEY, ignoreCase = true) ||
                command.equals(PROCESS_TRANSACTION, ignoreCase = true) ||
                command.equals(UPDATE_DEVICE_NAME, ignoreCase = true) ||
                command.equals(AIRTIME_BALANCE, ignoreCase = true) ||
                command.equals(SMS_SEND, ignoreCase = true)
    }

    fun ackAfterApply(command: String?): Boolean {
        return command.equals(UPDATE_DEVICE_NAME, ignoreCase = true)
    }
}
