package com.example.bingwahybrid.services

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.telecom.TelecomManager
import android.telephony.TelephonyManager
import android.util.Log
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.exceptions.UssdException
import com.example.bingwahybrid.utils.CustomUssdResponseCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.CompletableFuture
import javax.inject.Inject

class UssdProcessor @Inject constructor(
    private val context: Context,
    private val transactionRepository: TransactionRepository
): UssdInterface {
    companion object {
        private const val TAG = "UssdProcessor"
    }

    private val simSlotName = arrayOf("extra_asus_dial_use_dualsim",
        "com.android.phone.extra.slot", "slot", "simslot", "sim_slot", "subscription",
        "Subscription", "phone", "com.android.phone.DialingMode", "simSlot", "slot_id",
        "simId", "simnum", "phone_type", "slotId", "slotIdx")

    override fun dialUssd(ussdCode: String, receiverPhone: String, amount: Int, transactionId: UUID): CompletableFuture<String>? {
        val useDefault = false
        val simSlot = 0

        // Replace ussd code with the phone if if there is a BH text inside
        if(ussdCode.contains("BH")) {
            ussdCode.replace("BH", receiverPhone)
        }

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            println("Dialing USSD using newer versions")
            showToast(context, "Dialing USSD using newer versions")
            val res:CompletableFuture<String> = CompletableFuture<String>()
            if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.CALL_PHONE) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                if(ActivityCompat.shouldShowRequestPermissionRationale(context as android.app.Activity, android.Manifest.permission.CALL_PHONE)) {
                    println("Permission to call phone is required")
                    showToast(context, "Permission to call phone is required")
                } else {
                    ActivityCompat.requestPermissions(context, arrayOf(android.Manifest.permission.CALL_PHONE), 1)
                }
            }

            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            val simManager: TelephonyManager = tm.createForSubscriptionId(simSlot)

            CoroutineScope(Dispatchers.IO).launch {
                val callback = CustomUssdResponseCallback(
                    transactionId,
                    onSuccess = { id, response ->
                        println("USSD Response: $response")
                        showToast(context, "USSD Response: $response")
                        res.complete(response)
                        CoroutineScope(Dispatchers.IO).launch {
                            updateTransactionStatus(id, TransactionStatus.SUCCESS)
                        }
                    },
                    onFailure = { id, failureCode ->
                        println("USSD Response Failed: $failureCode")
                        showToast(context, "USSD Response Failed: $failureCode")
                        CoroutineScope(Dispatchers.IO).launch {
                            updateTransactionStatus(id, TransactionStatus.FAILED)
                        }
                        when (failureCode) {
                            TelephonyManager.USSD_ERROR_SERVICE_UNAVAIL -> res.completeExceptionally(UssdException("USSD_ERROR_SERVICE_UNAVAILABLE"))
                            TelephonyManager.USSD_RETURN_FAILURE -> res.completeExceptionally(UssdException("USSD_RETURN_FAILURE"))
                            else -> res.completeExceptionally(UssdException("Unknown USSD Error encountered"))
                        }
                    }
                )

                if (useDefault) {
                    tm.sendUssdRequest(ussdCode, callback, Handler(Looper.getMainLooper()))
                } else {
                    simManager.sendUssdRequest(ussdCode, callback, Handler(Looper.getMainLooper()))
                }
            }

            return res
        } else {
            println("Dialing USSD using older versions")
            showToast(context, "Dialing USSD using older versions")
            defaultUssdService(ussdCode, simSlot)
            return null
        }
    }

    override suspend fun updateTransactionStatus(transactionId: UUID, status: TransactionStatus) {
        println("Updating transaction status to $status")
        showToast(context, "Updating transaction status to $status")
        transactionRepository.updateTransactionStatus(transactionId, status)
    }

    private fun defaultUssdService(ussdCode: String, subscriptionId: Int){
        if(ContextCompat.checkSelfPermission(context, android.Manifest.permission.CALL_PHONE) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            if(ActivityCompat.shouldShowRequestPermissionRationale(context as android.app.Activity, android.Manifest.permission.CALL_PHONE)) {
                println("Permission to call phone is required")
                showToast(context, "Permission to call phone is required")
            } else {
                ActivityCompat.requestPermissions(context, arrayOf(android.Manifest.permission.CALL_PHONE), 1)
            }
        }

        try {
            val useDefault = false
            val intent = Intent(if (isTelephonyEnabled()) Intent.ACTION_CALL else Intent.ACTION_VIEW)

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            if(!useDefault){
                intent.putExtra("com.android.phone.extra.slot", true)
                intent.putExtra("Cdma_Supp", true)
                for (s in simSlotName) intent.putExtra(s, subscriptionId)

                if(ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_PHONE_STATE) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    if(ActivityCompat.shouldShowRequestPermissionRationale(context as android.app.Activity, android.Manifest.permission.READ_PHONE_STATE)) {
                        println("Permission to read phone state is required")
                        showToast(context, "Permission to read phone state is required")
                    } else {
                        ActivityCompat.requestPermissions(context, arrayOf(android.Manifest.permission.READ_PHONE_STATE), 1)
                    }
                }

                val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
                val phoneAccountHandleList = telecomManager.callCapablePhoneAccounts
                if(phoneAccountHandleList != null && phoneAccountHandleList.isNotEmpty()){
                    intent.putExtra("android.telecom.extra.PHONE_ACCOUNT_HANDLE", phoneAccountHandleList[subscriptionId])
                }
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, e.message ?: "An error occurred")
            showToast(context, e.message ?: "An error occurred")
        }
    }

    private fun isTelephonyEnabled(): Boolean{
        val tm = this.context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        return tm.phoneType != TelephonyManager.PHONE_TYPE_NONE
    }

    private fun showToast(context: Context, message: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }
}