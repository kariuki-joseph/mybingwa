package com.onebingwa.app.sms.infrastructure.handlers

import android.util.Log
import com.onebingwa.app.transactions.application.ports.inbound.TransactionsPort
import com.onebingwa.app.sms.domain.handler.PrioritizedSmsHandler
import com.onebingwa.app.sms.domain.model.SmsContext
import com.onebingwa.app.transactions.domain.usecases.MarkTransactionAsSuccessfulUseCase
import javax.inject.Inject

private const val TAG = "BingwaSokoniCommissionSmsHandler"

/**
 * Commission SMS matching previously required customer-scoped transaction queries.
 * Disabled until a server-driven completion flow replaces it.
 */
class BingwaSokoniCommissionSmsHandler @Inject constructor(
    @Suppress("unused") private val transactionRepository: TransactionsPort,
    @Suppress("unused") private val markTransactionAsSuccessfulUseCase: MarkTransactionAsSuccessfulUseCase,
) : PrioritizedSmsHandler {
    override val priority: Int = 50

    override suspend fun canHandle(context: SmsContext): Boolean = false

    override suspend fun handle(context: SmsContext) {
        Log.i(TAG, "Ignoring commission SMS: customer-keyed matching removed")
    }
}
