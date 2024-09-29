package com.example.bingwahybrid.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telephony.SmsMessage

class SmsReceiver : BroadcastReceiver() {
    private var smsListener: SmsListener? = null

    fun setMessageListener(smsListener: SmsListener) {
        this.smsListener = smsListener
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "android.provider.Telephony.SMS_RECEIVED") {
            decodeSms(intent)
        }
    }

    private fun decodeSms(intent: Intent) {
        val bundle: Bundle? = intent.extras
        if (bundle != null) {
            val pdus = bundle["pdus"] as? Array<*>
            if (pdus != null) {
                for (i in pdus.indices) {
                    val smsMessage = SmsMessage.createFromPdu(pdus[i] as ByteArray)
                    val sender = smsMessage.displayOriginatingAddress
                    val messageBody = smsMessage.displayMessageBody
                    smsListener?.onMessageReceived(sender, messageBody, 0)
                }
            }
        }
    }
}