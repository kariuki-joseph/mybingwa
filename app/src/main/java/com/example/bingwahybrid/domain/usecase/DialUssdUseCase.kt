package com.example.bingwahybrid.domain.usecase

import android.app.Activity
import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.bingwahybrid.domain.utils.Constants
import com.example.bingwahybrid.domain.workers.UssdDialerWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class DialUssdUseCase @Inject constructor(
    private val permissionHandler: PermissionHandlerUseCase,
    private val subscriptionIdFetcher: SubscriptionIdFetcherUseCase,
    @ApplicationContext private val context: Context,
) {
    suspend operator fun invoke(
        ussdCode: String,
        transactionId: UUID,
        time: Long = System.currentTimeMillis(),
    ) {
        if (!permissionHandler.hasNecessaryPermissions()) {
            permissionHandler.requestNecessaryPermissions(context as Activity)
            return
        }

        val subscriptionId = subscriptionIdFetcher.getUssdSubscriptionId()

        val workData = workDataOf(
            Constants.KEY_TRANSACTION_ID to transactionId,
            Constants.KEY_USSD to ussdCode,
            Constants.KEY_SUBSCRIPTION_ID to subscriptionId
        )

        val delay = time - System.currentTimeMillis()
        val ussdWork = OneTimeWorkRequestBuilder<UssdDialerWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setBackoffCriteria(BackoffPolicy.LINEAR, 3, TimeUnit.SECONDS)
            .setInputData(workData)
            .addTag(transactionId.toString())
            .build()

        val workManager = WorkManager.getInstance(context)

        workManager.enqueueUniqueWork(
            transactionId.toString(),
            ExistingWorkPolicy.REPLACE,
            ussdWork
        )
    }
}