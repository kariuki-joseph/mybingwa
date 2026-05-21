package com.example.bingwahybrid.domain.customers.model

import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits
import org.json.JSONObject
import java.util.UUID

data class Customer(
    val id: Int,
    val stableId: UUID?,
    val name: String,
    val phone: String,
    val accountBalance: Int = 0,
    val lastPurchaseTime: Long = System.currentTimeMillis(),
    val isSavedInContacts: Boolean = false,
    val isBlackListed: Boolean = false,
    val e164: String? = null,
    val contactLookupKey: String? = null,
    val nameSearchKey: String? = null,
) {
    fun engageBotSessionId(): String = formatPhoneToTenDigits(phone)

    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("stableId", stableId?.toString() ?: JSONObject.NULL)
            put("name", name)
            put("phone", phone)
            put("isBlacklisted", isBlackListed)
            put("e164", e164 ?: JSONObject.NULL)
        }
    }
}