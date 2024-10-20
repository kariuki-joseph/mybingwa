package com.example.bingwahybrid.workers

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.telecom.TelecomManager
import android.telephony.TelephonyManager
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.bingwahybrid.utils.Constants
import com.example.bingwahybrid.utils.CustomUssdResponseCallback
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.future.await
import kotlinx.coroutines.withContext
import java.util.concurrent.CompletableFuture

private const val TAG = "UssdWorker"

class UssdDialerWorker(
    context: Context,
    workerParams: WorkerParameters
): CoroutineWorker(context, workerParams) {
    private val simSlotName = arrayOf("extra_asus_dial_use_dualsim",
        "com.android.phone.extra.slot", "slot", "simslot", "sim_slot", "subscription",
        "Subscription", "phone", "com.android.phone.DialingMode", "simSlot", "slot_id",
        "simId", "simnum", "phone_type", "slotId", "slotIdx")

    override suspend fun doWork(): Result {
        val transactionId = inputData.getString(Constants.KEY_TRANSACTION_ID) ?: ""
        val ussd = inputData.getString(Constants.KEY_USSD) ?: ""
        val subscriptionId = inputData.getInt(Constants.KEY_SUBSCRIPTION_ID, 0)

        return withContext(Dispatchers.IO){
            return@withContext try {
                if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    Log.d(TAG, "Dialing USSD using newer versions")
                    val result = updatedUssdService(ussd, subscriptionId, transactionId).await()
                    result
                } else {
                    Log.d(TAG, "Dialing USSD using older versions")
                    defaultUssdService(ussd, subscriptionId)

                    val outputData = workDataOf(
                        Constants.KEY_TRANSACTION_ID to transactionId,
                        Constants.KEY_USSD_SUCCESS to true,
                        Constants.KEY_USSD_RESPONSE to "USSD request sent successfully"
                    )
                    Result.success(outputData) // For older versions, assume success
                }
            } catch (throwable: Throwable){
                Log.e(TAG, "failed to run ussd", throwable)
                Result.retry() // retry in case of unexpected failure
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun defaultUssdService(ussdCode: String, subscriptionId: Int) {
        val intent = Intent(Intent.ACTION_CALL)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        // Set the USSD code as data for the intent
        intent.data = Uri.parse("tel:${Uri.encode(ussdCode)}")
        // Additional extras for calling
        intent.putExtra("com.android.phone.extra.slot", true)
        intent.putExtra("Cdma_Supp", true)

        // Loop through SIM slot names to set subscription ID
        for (s in simSlotName) {
            intent.putExtra(s, subscriptionId)
        }

        // Get the TelecomManager instance
        val telecomManager = applicationContext.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
        val phoneAccountHandleList = telecomManager.callCapablePhoneAccounts

        // Check if we have any capable phone accounts and set the phone account handle
        if (phoneAccountHandleList != null && phoneAccountHandleList.isNotEmpty()) {
            intent.putExtra("android.telecom.extra.PHONE_ACCOUNT_HANDLE", phoneAccountHandleList[subscriptionId])
        }

        // Start the activity to make the call
        applicationContext.startActivity(intent)
    }


    @SuppressLint("MissingPermission", "NewApi")
    private fun updatedUssdService(ussdCode: String, subscriptionId: Int, transactionId: String): CompletableFuture<Result> {
        val res = CompletableFuture<Result>()

        val tm = applicationContext.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        val simManager: TelephonyManager = tm.createForSubscriptionId(subscriptionId)

        val callback = CustomUssdResponseCallback(
            transactionId,
            onSuccess = { id, response ->
                Log.d(TAG, "USSD Response: $response")
                // set success result with response
                val outputData = workDataOf(
                    Constants.KEY_TRANSACTION_ID to id,
                    Constants.KEY_USSD_SUCCESS to true,
                    Constants.KEY_USSD_RESPONSE to response
                )
                res.complete(Result.success(outputData))
            },
            onFailure = { id, failureCode ->
               Log.d(TAG, "USSD Failed with code: $failureCode")
                // set failure result with failure code
                val errorMessage = when(failureCode) {
                    TelephonyManager.USSD_ERROR_SERVICE_UNAVAIL -> "USSD_ERROR_SERVICE_UNAVAILABLE"
                    TelephonyManager.USSD_RETURN_FAILURE -> "USSD_RETURN_FAILURE"
                    else -> "Unknown USSD Error"
                }
                Log.e(TAG, "Error: $errorMessage")

                val outputData = workDataOf(
                    Constants.KEY_TRANSACTION_ID to transactionId,
                    Constants.KEY_USSD_SUCCESS to false,
                    Constants.KEY_USSD_RESPONSE to errorMessage
                )
                res.complete(Result.failure(outputData))
            }
        )


        simManager.sendUssdRequest(ussdCode, callback, Handler(Looper.getMainLooper()))
        return res
    }
}