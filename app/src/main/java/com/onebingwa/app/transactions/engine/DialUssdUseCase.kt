package com.onebingwa.app.transactions.engine

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.transactions.domain.guards.TransactionStatusTransitionPolicy
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import com.onebingwa.app.transactions.engine.validation.TransactionValidator
import com.onebingwa.app.transactions.engine.validation.enums.ValidationResult
import com.onebingwa.app.transactions.infrastructure.workers.ScheduleTransactionWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private const val TAG = "DialUssdUseCase"

class DialUssdUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val validators: Set<@JvmSuppressWildcards TransactionValidator>,
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val workerCredentials: WorkerCredentialPort,
) {
    suspend operator fun invoke(
        transaction: Transaction,
        time: Long = System.currentTimeMillis(),
    ) {
        if (!mayDial(transaction)) {
            Log.w(
                TAG,
                "Skip dial id=${transaction.id} type=${transaction.type} namespace=${transaction.namespace}",
            )
            if (transaction.type == TransactionType.AIRTIME_BALANCE_CHECK) {
                throw Exception("Cannot dial airtime balance check: no USSD-capable membership")
            }
            return
        }

        if (transaction.isAlreadySucceeded()) {
            return
        }

        if (!runValidators(transaction)) {
            return
        }

        val delay = maxOf(0, time - System.currentTimeMillis())
        val thirtySeconds = TimeUnit.SECONDS.toMillis(30)

        if (delay in 0..thirtySeconds) {
            enqueueImmediate(transaction)
        } else {
            val inputData = Data.Builder()
                .putString(ScheduleTransactionWorker.TRANSACTION_ID, transaction.id.toString())
                .build()

            val workRequest =
                OneTimeWorkRequestBuilder<ScheduleTransactionWorker>().setInputData(inputData)
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .addTag(transaction.id.toString()).build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                transaction.id.toString(), ExistingWorkPolicy.REPLACE, workRequest
            )
        }
    }

    private fun enqueueImmediate(transaction: Transaction) {
        if (!ongoingTransactionsRepository.add(transaction)) {
            return
        }
        transactionRepository.addLiveTransaction(transaction)

        if (!UssdDialerService.isRunning) {
            context.startService(Intent(context, UssdDialerService::class.java))
        }
    }

    private suspend fun runValidators(transaction: Transaction): Boolean {
        for (validator in validators) {
            when (val result = validator.validate(transaction)) {
                is ValidationResult.Failure -> {
                    if (result.message != TransactionStatusTransitionPolicy.ABORT_MESSAGE) {
                        transactionRepository.addLiveTransaction(transaction)
                    }
                    updateTransactionUseCase(
                        transaction.copy(
                            status = result.status,
                            responseMessage = result.message,
                        ),
                    )
                    return false
                }

                is ValidationResult.Success -> continue
            }
        }
        return true
    }

    private fun mayDial(transaction: Transaction): Boolean {
        if (transaction.type == TransactionType.AIRTIME_BALANCE_CHECK) {
            return workerCredentials.memberships().mayQueryAirtime()
        }
        val namespace = transaction.namespace.trim()
        return if (namespace.isNotEmpty()) {
            workerCredentials.getMembership(namespace)?.allowsUssdDial() == true
        } else {
            workerCredentials.memberships().canRunUssd()
        }
    }
}
