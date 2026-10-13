package com.onebingwa.app.sms.infrastructure.adapters.outbound

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SmsManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.onebingwa.app.sms.application.ports.outbound.SmsSender
import com.onebingwa.app.subscriptions.domain.usecase.SubscriptionIdFetcherUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SmsManagerSmsSender"

@Singleton
class SmsManagerSmsSender @Inject constructor(
    @ApplicationContext private val context: Context,
    private val subscriptionIdFetcherUseCase: SubscriptionIdFetcherUseCase,
) : SmsSender {
    override suspend fun send(
        receiverPhone: String,
        message: String,
        simSlot: Int?,
        subscriptionId: Int?,
    ) {
        if (!hasSmsPermissions()) return

        try {
            val preferredSubscriptionId = subscriptionId
                ?: simSlot?.let { subscriptionIdFetcherUseCase.getSubscriptionIdForSimSlot(it) }
                ?: subscriptionIdFetcherUseCase.getSmsSimSubscriptionId()

            val smsManager = getSmsManager(preferredSubscriptionId)
                ?: throw Exception("Could not get SMS Manger instance")

            if (message.length > 160) {
                val messageParts = smsManager.divideMessage(message)
                smsManager.sendMultipartTextMessage(
                    receiverPhone,
                    null,
                    messageParts,
                    null,
                    null
                )
            } else {
                smsManager.sendTextMessage(receiverPhone, null, message, null, null)
            }

        } catch (e: Exception) {
            Log.e(TAG, "Failed to send SMS: ${e.message}")
        }
    }

    @SuppressLint("NewApi")
    private fun getSmsManager(subscriptionId: Int): SmsManager? {
        return try {
            val smsManager = context.getSystemService(SmsManager::class.java)
            if (subscriptionId != -1) {
                smsManager.createForSubscriptionId(subscriptionId)
            } else {
                smsManager
            }
        } catch (_: Exception) {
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
