package com.onebingwa.app.centrifugo.domain.port.outbound

interface SendMoneyPort {
    suspend fun send(
        offerCode: String,
        phone: String,
        amount: Int,
        transferId: String,
    )
}
