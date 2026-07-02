package com.example.bingwahybrid.infrastructure.sms.handlers

import com.example.bingwahybrid.domain.statistics.repository.BalanceRepository
import com.example.bingwahybrid.domain.sms.enums.SmsType
import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.model.SmsContext
import com.example.bingwahybrid.domain.sms.utils.getSmsType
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