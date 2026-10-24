package com.onebingwa.app.transactions.application.ports.outbound

/**
 * [namespace] is the app partition (backend `cluster_id`).
 */
interface SendMoneyPort {
    suspend fun send(
        offerCode: String,
        phone: String,
        amount: Int,
        transferId: String,
        namespace: String,
    )
}
