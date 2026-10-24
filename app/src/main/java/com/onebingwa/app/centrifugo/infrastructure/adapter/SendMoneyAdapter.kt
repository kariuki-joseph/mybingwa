package com.onebingwa.app.centrifugo.infrastructure.adapter

import android.util.Log
import com.onebingwa.app.transactions.application.ports.outbound.SendMoneyPort
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SendMoneyAdapter"

/**
 * Local invent-a-run removed. Payment USSD only runs from a claimed Job
 * (JobAvailable → claim → commandId + fencingToken + job spec).
 */
@Singleton
class SendMoneyAdapter @Inject constructor() : SendMoneyPort {
    override suspend fun send(
        offerCode: String,
        phone: String,
        amount: Int,
        transferId: String,
        namespace: String,
    ) {
        Log.w(
            TAG,
            "Refusing local send_money; use JobAvailable/claim path " +
                "offerCode=$offerCode transferId=$transferId namespace=$namespace",
        )
        throw UnsupportedOperationException(
            "Worker does not invent offer runs. Wait for JobAvailable and claim the assignment.",
        )
    }
}
