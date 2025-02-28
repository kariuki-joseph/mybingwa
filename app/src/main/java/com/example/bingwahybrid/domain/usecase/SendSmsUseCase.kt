package com.example.bingwahybrid.domain.usecase

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import android.util.Log
import androidx.core.content.ContextCompat
import javax.inject.Inject

private const val TAG = "SendSmsUseCase"

class SendSmsUseCase @Inject constructor(
    private val context: Context,
    private val subscriptionIdFetcherUseCase: SubscriptionIdFetcherUseCase,
) {
    suspend operator fun invoke(receiverPhone: String, message: String) {
        if (!hasSmsPermissions()) {
            Log.e(TAG, "Missing SMS permissions. Cannot send message.")
            return
        }

        try {
            val subscriptionId =
                subscriptionIdFetcherUseCase.getSmsSimSubscriptionId()
            val smsManager = getSmsManager(subscriptionId)
                ?: throw Exception("Could not get SMS Manger instance")


            // For long messages, use sendMultipartTextMessage
            if (message.length > 160) {
                val messageParts = smsManager.divideMessage(message)
                smsManager.sendMultipartTextMessage(
                    receiverPhone,
                    null,
                    messageParts,
                    null,
                    null
                )
                Log.d(TAG, "Sent multipart message to $receiverPhone")
            } else {
                smsManager.sendTextMessage(receiverPhone, null, message, null, null)
                Log.d(TAG, "Sent message to $receiverPhone")
            }

        } catch (e: Exception) {
            Log.e(TAG, "Failed to send SMS: ${e.message}")
        }
    }

    @SuppressLint("NewApi")
    private fun getSmsManager(subscriptionId: Int): SmsManager? {
        return try {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    SmsManager.getSmsManagerForSubscriptionId(subscriptionId)
                }

                Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> {
                    SmsManager.getDefault().createForSubscriptionId(subscriptionId)
                }

                else -> {
                    SmsManager.getDefault()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting SmsManager: ${e.message}")
            null
        }
    }

    private fun hasSmsPermissions(): Boolean {
        val sendSmsPermission =
            ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
        val readPhoneStatePermission =
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)

        return sendSmsPermission == PackageManager.PERMISSION_GRANTED &&
                readPhoneStatePermission == PackageManager.PERMISSION_GRANTED
    }
}