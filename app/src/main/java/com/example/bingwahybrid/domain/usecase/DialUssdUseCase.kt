package com.example.bingwahybrid.domain.usecase

import android.app.Activity
import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.workDataOf
import com.example.bingwahybrid.domain.utils.Constants
import com.example.bingwahybrid.domain.workers.UssdDialerWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class DialUssdUseCase @Inject constructor(
    private val permissionHandler: PermissionHandlerUseCase,
    private val subscriptionIdFetcher: SubscriptionIdFetcherUseCase,
    @ApplicationContext private val context: Context,
) {
    suspend operator fun invoke(
        ussdCode: String,
        transactionId: String,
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
        val ussdWork = OneTimeWorkRequestBuilder<UssdDialerWorker>().setInitialDelay(
            delay,
            TimeUnit.MILLISECONDS
        ).setBackoffCriteria(BackoffPolicy.LINEAR, WorkRequest.MIN_BACKOFF_MILLIS, TimeUnit.MILLISECONDS)
            .setInputData(workData)
            .addTag(transactionId).build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            transactionId, ExistingWorkPolicy.REPLACE, ussdWork
        )
    }
}