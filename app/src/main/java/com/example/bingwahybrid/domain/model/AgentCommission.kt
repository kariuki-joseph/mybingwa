package com.example.bingwahybrid.domain.model

import org.json.JSONObject

data class AgentCommission(
    val date: String,
    val amount: Double,
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("date", date)
            put("amount", amount)
        }
    }
}