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
    fun snapshotAmount(): Double =
        AirtimeBalance.reportable(workerCredentials.memberships()) {
            balanceRepository.getAirtimeBalance().value
        }.amount

    suspend fun query(): AirtimeBalance =
        AirtimeBalance.query(workerCredentials.memberships()) {
            balanceRepository.refreshAirtimeBalance()
        }

    suspend fun refresh(): Boolean {
        if (!workerCredentials.memberships().mayQueryAirtime()) return false
        query()
        return true
    }
}
