package com.example.bingwahybrid.domain.customers.model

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
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("stableId", stableId?.toString() ?: JSONObject.NULL)
            put("name", name)
            put("phone", phone)
            put("isBlacklisted", isBlackListed)
        }
    }
}