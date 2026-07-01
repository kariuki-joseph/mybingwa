package com.example.bingwahybrid.infrastructure.sms.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telephony.SmsMessage
import android.util.Log
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.app_lifecycle.interfaces.AppControl
import com.example.bingwahybrid.domain.usecase.SubscriptionIdFetcherUseCase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

private const val TAG = "SmsReceiver"

@AndroidEntryPoint
class SmsBroadcastReceiver : BroadcastReceiver() {
    @Inject
    lateinit var appControl: AppControl

    @Inject
    lateinit var subscriptionIdFetcherUseCase: SubscriptionIdFetcherUseCase

    private val messageParts = mutableMapOf<String, StringBuilder>()

    override fun onReceive(context: Context, intent: Intent) {
        if (appControl.appState.value == AppState.STATE_STOPPED) return

        if (intent.action == "android.provider.Telephony.SMS_RECEIVED") {
            decodeSms(context, intent)
        }
    }

    private fun decodeSms(context: Context, intent: Intent) {
        val bundle: Bundle? = intent.extras
        if (bundle != null) {
            val pdus = bundle["pdus"] as? Array<*>
            if (pdus != null) {
                val subscriptionId = bundle.getInt("subscription", -1)
                val simSlot = subscriptionIdFetcherUseCase.getSlotFromSubId(subscriptionId)

                try {
                    val smsMessage = SmsMessage.createFromPdu(pdus[0] as ByteArray)
                    if (smsMessage != null) {
                        val sender = smsMessage.displayOriginatingAddress
                        val timestamp = smsMessage.timestampMillis
                        val messageId = "$sender-$timestamp"

                        if (!messageParts.containsKey(messageId)) {
                            messageParts[messageId] = StringBuilder()
                        }

                        for (i in pdus.indices) {
                            val partMessage = SmsMessage.createFromPdu(pdus[i] as ByteArray)
                            if (partMessage != null) {
                                val messageBody = partMessage.displayMessageBody
                                messageParts[messageId]?.append(messageBody)
                            } else {
                                Log.e(TAG, "Part message is null for PDU index $i")
                            }
                        }

                        val fullMessage = messageParts[messageId].toString()
                        messageParts.remove(messageId)

                        val serviceIntent =
                            Intent(context, SmsProcessingService::class.java).apply {
                                putExtra("message", fullMessage)
                                putExtra("sender", sender)
                                putExtra("simSlot", simSlot)
                                putExtra("subscriptionId", subscriptionId)
                                putExtra("timestamp", timestamp)
                            }
                        context.startForegroundService(serviceIntent)
                    } else {
                        Log.e(TAG, "SmsMessage is null for the first PDU")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Exception while decoding SMS: ${e.message}")
                }
            } else {
                Log.e(TAG, "PDUs array is null")
            }
        } else {
            Log.e(TAG, "Bundle is null")
        }
    }
}