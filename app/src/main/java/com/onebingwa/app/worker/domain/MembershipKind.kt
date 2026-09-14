package com.onebingwa.app.worker.domain

/** Backend Connect devices are tagged `personal:connect` and use a null cluster id. */
const val CONNECT_NAMESPACE = "personal:connect"

enum class MembershipKind {
    WORKER,
    CONNECT,
}

data class OfferSellPrice(
    val clusterId: String,
    val offerId: String,
    val sellAmounts: List<Int>,
)
