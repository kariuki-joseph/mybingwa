package com.onebingwa.app.centrifugo.domain.model

object Commands {
    const val USSD = "ussd"
    const val USSD_RUN = "ussd.run"
    const val OFFER_RUN = "offer.run"
    const val SEND_MONEY = "send_money"
    const val PROCESS_TRANSACTION = "process_transaction"
    const val SUCCESS_PATTERNS_SYNC = "success_patterns.sync"
    const val VERIFIED_OFFERS_SYNC = "verified_offers.sync"
}
