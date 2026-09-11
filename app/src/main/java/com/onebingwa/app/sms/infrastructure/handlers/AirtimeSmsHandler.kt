package com.onebingwa.app.sms.infrastructure.handlers

import com.onebingwa.app.airtime.domain.repository.BalanceRepository
import com.onebingwa.app.sms.domain.enums.SmsType
import com.onebingwa.app.sms.domain.handler.PrioritizedSmsHandler
import com.onebingwa.app.sms.domain.model.SmsContext
import com.onebingwa.app.sms.domain.utils.getSmsType
import javax.inject.Inject

class AirtimeSmsHandler @Inject constructor(
    private val balanceRepository: BalanceRepository,
) : PrioritizedSmsHandler {
    override val priority: Int = 10

    override suspend fun canHandle(context: SmsContext): Boolean {
        return getSmsType(context.message) === SmsType.AIRTIME_BALANCE
    }

    override suspend fun handle(context: SmsContext) {
        balanceRepository.parseAndUpdateAirtimeBalance(context.message)
    }
}