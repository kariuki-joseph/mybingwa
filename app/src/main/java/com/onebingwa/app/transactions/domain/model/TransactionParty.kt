package com.onebingwa.app.transactions.domain.model

import com.onebingwa.app.domain.utils.formatPhoneToTenDigits
import org.json.JSONObject

/**
 * Lightweight phone/name identity for EngageBot session keys and SMS templates.
 * Persistent customer rows live on [com.onebingwa.app.customers.domain.model.Customer]
 * and are related from [Transaction] via [Transaction.customerId].
 */
data class TransactionParty(
    val phone: String,
    val name: String = phone,
) {
    fun engageBotSessionId(): String = formatPhoneToTenDigits(phone)

    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("name", name)
            put("phone", phone)
        }
    }

    companion object {
        const val MASKED_PHONE = "0700***000"
        const val MASKED_NAME = "Unknown Customer"
        const val DEVICE_PHONE = "0000000000"

        val MASKED = TransactionParty(phone = MASKED_PHONE, name = MASKED_NAME)
        val DEVICE = TransactionParty(phone = DEVICE_PHONE, name = "Device SIM")

        fun of(phone: String, name: String = phone): TransactionParty {
            val formatted = if ('*' in phone) phone else formatPhoneToTenDigits(phone)
            return TransactionParty(
                phone = formatted,
                name = name.trim().ifEmpty { formatted },
            )
        }
    }
}
