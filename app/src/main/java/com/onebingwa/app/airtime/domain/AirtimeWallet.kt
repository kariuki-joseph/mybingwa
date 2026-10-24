package com.onebingwa.app.airtime.domain

import com.onebingwa.app.airtime.domain.repository.BalanceRepository
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AirtimeWallet @Inject constructor(
    private val workerCredentials: WorkerCredentialPort,
    private val balanceRepository: BalanceRepository,
) {
    fun snapshotAmount(): Double {
        if (!workerCredentials.memberships().requiresUssdDial()) return 0.0
        return AirtimeBalance.parseAmount(balanceRepository.getAirtimeBalance())
    }

    suspend fun refresh(): Boolean {
        if (!workerCredentials.memberships().mayQueryAirtime()) return false
        balanceRepository.refreshAirtimeBalance()
        return true
    }
}
