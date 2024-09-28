package com.example.bingwahybrid.service.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telephony.SmsMessage
import android.telephony.SubscriptionManager
import android.util.Log

class SmsReceiver() : BroadcastReceiver() {
    private var listener: SmsListener? = null
    private var subscriptionManager: SubscriptionManager? = null

    constructor(listener: SmsListener, context: Context) : this() {
        this.listener = listener
        this.subscriptionManager = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "android.provider.Telephony.SMS_RECEIVED") {
            readSms(intent, context)
        }
    }

    private fun readSms(intent: Intent, context: Context) {
        val bundle: Bundle? = intent.extras
        if (bundle != null) {
            val pdus = bundle["pdus"] as? Array<*>
            if (pdus != null) {
                for (i in pdus.indices) {
                    val smsMessage = SmsMessage.createFromPdu(pdus[i] as ByteArray)
                    val sender = smsMessage.displayOriginatingAddress
                    val messageBody = smsMessage.displayMessageBody
                    listener?.onMessageReceived(sender, messageBody, 0)
                }
            }
        }
    }
}