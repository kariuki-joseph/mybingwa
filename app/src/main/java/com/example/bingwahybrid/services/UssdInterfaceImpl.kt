package com.example.bingwahybrid.services

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.TelephonyManager
import android.util.Log

class UssdInterfaceImpl (private val context: Context): UssdInterface {
    companion object {
        private const val TAG = "UssdService"
    }

    private val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    override fun dialUssd(ussdCode: String) {
        try {
            val ussdUri = "tel:${Uri.encode(ussdCode)}"
            val intent = Intent(Intent.ACTION_CALL, Uri.parse(ussdUri))
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, e.message ?: "An error occurred")
        }
    }

    override fun cancelUssd() {

    }

}