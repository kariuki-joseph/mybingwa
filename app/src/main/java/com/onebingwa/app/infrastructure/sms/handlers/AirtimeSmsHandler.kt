package com.onebingwa.app.infrastructure.sms.handlers

import com.onebingwa.app.domain.statistics.repository.BalanceRepository
import com.onebingwa.app.domain.sms.enums.SmsType
import com.onebingwa.app.domain.sms.handler.PrioritizedSmsHandler
import com.onebingwa.app.domain.sms.model.SmsContext
import com.onebingwa.app.domain.sms.utils.getSmsType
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