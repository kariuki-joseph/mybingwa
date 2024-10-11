package com.example.bingwahybrid.services

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.TelephonyManager
import android.util.Log
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.repository.TransactionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

class UssdInterfaceImpl @Inject constructor(
    private val context: Context,
    private val transactionRepository: TransactionRepository
): UssdInterface {
    companion object {
        private const val TAG = "UssdService"
    }

    private val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    override fun dialUssd(ussdCode: String, amount: Int, transactionId: UUID) {
        try {
            println("Dialing USSD Code... $ussdCode")
            val ussdUri = "tel:${Uri.encode(ussdCode)}"
            val intent = Intent(Intent.ACTION_CALL, Uri.parse(ussdUri))
            context.startActivity(intent)

            CoroutineScope(Dispatchers.IO).launch {
                delay(45000) // Delay for 45 seconds
                updateTransactionStatus(transactionId, TransactionStatus.SUCCESS) // Replace with the new status
            }
        } catch (e: Exception) {
            Log.e(TAG, e.message ?: "An error occurred")
        }
    }

    override suspend fun updateTransactionStatus(transactionId: UUID, status: TransactionStatus) {
        println("Updating transaction status to $status")
        transactionRepository.updateTransactionStatus(transactionId, status)
    }
}