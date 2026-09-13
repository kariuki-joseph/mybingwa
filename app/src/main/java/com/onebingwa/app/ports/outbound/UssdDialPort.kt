package com.onebingwa.app.ports.outbound

interface UssdDialPort {
    suspend fun dial(ussdCode: String, simSlot: Int? = null)
}
