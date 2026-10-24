package com.onebingwa.app.transactions.application.ports.outbound

interface UssdDialPort {
    suspend fun dial(ussdCode: String, simSlot: Int? = null)
}
