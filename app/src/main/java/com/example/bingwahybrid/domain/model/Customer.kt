package com.example.bingwahybrid.domain.model

import org.json.JSONObject

data class Customer(
    val id: Int,
    val name: String,
    val phone: String,
    val accountBalance: Int = 0,
    val lastPurchaseTime: Long = System.currentTimeMillis(),
    val isSavedInContacts: Boolean = false,
    val isBlackListed: Boolean = false,
) {
    fun toJson(): JSONObject{
        return JSONObject().apply {
            put("id", id)
            put("name", name)
            put("phone", phone)
            put("isBlacklisted", isBlackListed)
        }
    }
}