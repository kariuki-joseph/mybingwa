package com.onebingwa.app.centrifugo.domain.port.outbound

interface UssdDialPort {
    suspend fun dial(ussdCode: String, simSlot: Int? = null)
}
