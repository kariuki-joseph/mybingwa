package com.example.bingwahybrid.services

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.work.BackoffPolicy
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.bingwahybrid.data.repository.PrefsRepository
import com.example.bingwahybrid.utils.Constants
import com.example.bingwahybrid.utils.WorkConfig
import com.example.bingwahybrid.workers.DatabaseUpdateWorker
import com.example.bingwahybrid.workers.UssdDialerWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private const val TAG = "UssdProcessor"

class UssdProcessor @Inject constructor(
    private val context: Context,
    private val prefsRepository: PrefsRepository,
) : UssdInterface {

    override fun dialUssd(
        ussdCode: String,
        receiverPhone: String,
        amount: Int,
        transactionId: UUID,
    ) {
        // Replace ussd code with the phone if if there is a BH text inside
        var formattedUssd = ussdCode
        if (ussdCode.contains("BH")) {
            formattedUssd = ussdCode.replace("BH", receiverPhone)
        }

        Log.d(TAG, "Dialing USSD code: $formattedUssd")

        if (!hasCallPermissions()) {
            Log.d(TAG, "Call Permissions not granted")
            requestCallPermissions()
            return
        }

        if (!hasReadPhoneStatePermissions()) {
            Log.d(TAG, "Read Phone State Permissions not granted")
            requestReadPhoneStatePermissions()
            return
        }

        // get subscriptionId for dialing ussd
        val simSlot = prefsRepository.getUssdSimSlot()
        val subscriptionId = getSubscriptionIdForSimSlot(simSlot)
        if (subscriptionId == null) {
            Log.e(TAG, "Invalid subscription id for dialing USSD")
            return
        }

        // schedule work using WorkManager
        // work data
        val workData: Data = workDataOf(
            Constants.KEY_TRANSACTION_ID to transactionId.toString(),
            Constants.KEY_USSD to formattedUssd,
            Constants.KEY_SUBSCRIPTION_ID to subscriptionId
        )

        // work to dial ussd
        val delay = WorkConfig.delayForTime(0, 2)
        val ussdWork = OneTimeWorkRequestBuilder<UssdDialerWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setBackoffCriteria(BackoffPolicy.LINEAR, 10, TimeUnit.SECONDS)
            .setInputData(workData)
            .addTag(transactionId.toString())
            .build()

        // work to update transaction status to database
        val databaseUpdateWork = OneTimeWorkRequestBuilder<DatabaseUpdateWorker>()
            .setBackoffCriteria(BackoffPolicy.LINEAR, 10, TimeUnit.SECONDS)
            .addTag(transactionId.toString())
            .build()

        // schedule work
        CoroutineScope(Dispatchers.IO).launch {
            Log.d(TAG, "Enqueuing work")
            WorkManager.getInstance(context)
                .beginWith(ussdWork)
                .then(databaseUpdateWork)
                .enqueue()

        }
    }

    private fun hasCallPermissions(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CALL_PHONE
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    private fun requestCallPermissions() {
        if (!ActivityCompat.shouldShowRequestPermissionRationale(
                context as Activity,
                android.Manifest.permission.CALL_PHONE
            )
        ) {
            ActivityCompat.requestPermissions(
                context,
                arrayOf(android.Manifest.permission.CALL_PHONE),
                1
            )
        }
    }

    private fun hasReadPhoneStatePermissions(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_PHONE_STATE
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    private fun requestReadPhoneStatePermissions() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(
                context as Activity,
                android.Manifest.permission.READ_PHONE_STATE
            )
        ) {
            println("Permission to read phone state is required")
        } else {
            ActivityCompat.requestPermissions(
                context,
                arrayOf(android.Manifest.permission.READ_PHONE_STATE),
                1
            )
        }
    }

    // get subscriptionId for a certain sim slot
    @SuppressLint("MissingPermission")
    private fun getSubscriptionIdForSimSlot(simSlot: Int): Int? {
        val simSlotIndex = simSlot - 1
        val subscriptionManager =
            context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager
        val activeSubscriptionInfoList = subscriptionManager.activeSubscriptionInfoList
        if (simSlotIndex < 0 || simSlotIndex >= activeSubscriptionInfoList.size) {
            // invalid sim slot index
            return null
        }
        val subscriptionInfo: SubscriptionInfo = activeSubscriptionInfoList[simSlotIndex]
        return subscriptionInfo.subscriptionId
    }
}