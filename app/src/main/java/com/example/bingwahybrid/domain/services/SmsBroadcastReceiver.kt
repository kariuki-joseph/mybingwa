package com.example.bingwahybrid.domain.services

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.SmsMessage
import android.telephony.SubscriptionManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

private const val TAG = "SmsReceiver"

@AndroidEntryPoint
class SmsReceiver : BroadcastReceiver() {
    @Inject
    lateinit var appControl: AppControl

    private val messageParts = mutableMapOf<String, StringBuilder>()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "android.provider.Telephony.SMS_RECEIVED") {

            if (appControl.appState.value != AppState.STATE_STOPPED) {
                decodeSms(context, intent)
            }
        }
    }

    private fun decodeSms(context: Context, intent: Intent) {
        val bundle: Bundle? = intent.extras
        if (bundle != null) {
            val pdus = bundle["pdus"] as? Array<*>
            if (pdus != null) {
                val subscriptionId = bundle.getInt("subscription", -1)
                val simSlot = getSimSlotForSubscription(context, subscriptionId)

                try {
                    // Extract sender information from the first PDU
                    val smsMessage = SmsMessage.createFromPdu(pdus[0] as ByteArray)
                    if (smsMessage != null) {
                        val sender = smsMessage.displayOriginatingAddress
                        val timestamp = smsMessage.timestampMillis
                        val messageId = "$sender-$timestamp" // Unique key based on sender and timestamp

                        // Initialize StringBuilder for this messageId if not already present
                        if (!messageParts.containsKey(messageId)) {
                            messageParts[messageId] = StringBuilder()
                        }

                        // Iterate through all PDUs and append the message bodies
                        for (i in pdus.indices) {
                            val partMessage = SmsMessage.createFromPdu(pdus[i] as ByteArray)
                            if (partMessage != null) {
                                val messageBody = partMessage.displayMessageBody
                                // Append message body to the StringBuilder
                                messageParts[messageId]?.append(messageBody)
                            } else {
                                Log.e(TAG, "Part message is null for PDU index $i")
                            }
                        }

                        // After processing all parts, send the complete message
                        val fullMessage = messageParts[messageId].toString()

                        // Clean up the message parts map for this messageId
                        messageParts.remove(messageId)
                        // start foreground service with SMS data
                        val serviceIntent = Intent(context, SmsProcessingService::class.java).apply {
                            putExtra("message", fullMessage)
                            putExtra("sender", sender)
                            putExtra("simSlot", simSlot)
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

    @SuppressLint("MissingPermission")
    private fun getSimSlotForSubscription(context: Context, subscriptionId: Int): Int {
        if (subscriptionId == -1) {
            return -1 // Unknown SIM slot
        }

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.e(TAG, "Permission READ_PHONE_STATE not granted")
            return -1
        }

        return try {
            val subscriptionManager =
                context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager
            val subscriptionInfo = subscriptionManager.getActiveSubscriptionInfo(subscriptionId)
            subscriptionInfo?.simSlotIndex ?: -1
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException: ${e.message}")
            -1
        } catch (e: Exception) {
            Log.e(TAG, "Exception: ${e.message}")
            -1
        }
    }
}