package com.example.bingwahybrid.domain.sms.usecases

import android.content.Context
import android.util.Log
import com.example.bingwahybrid.domain.sms.model.RawSmsMessage
import androidx.core.net.toUri
import com.example.bingwahybrid.domain.usecase.SubscriptionIdFetcherUseCase

private const val TAG = "ReadMpesaMessagesUseCase"
class ReadMpesaMessagesUseCase(
    private val context: Context,
    private val subscriptionIdFetcherUseCase: SubscriptionIdFetcherUseCase,
) {
    operator fun invoke(bufferSize: Int = 15): List<RawSmsMessage> {
        val uri = "content://sms/inbox".toUri()
        val projection = arrayOf("body", "address", "date", "sub_id")
        val selection = "address = ?" // Exact match for MPESA
        val selectionArgs = arrayOf("MPESA")

        val messagesList = mutableListOf<RawSmsMessage>()

        val cursor = context.contentResolver.query(
            uri,
            projection,
            selection,
            selectionArgs,
            "date DESC LIMIT $bufferSize"
        ) ?: run {
            Log.e(TAG, "Cursor is null")
            return emptyList()
        }

        cursor.use {
            val bodyIndex = it.getColumnIndex("body")
            val senderIndex = it.getColumnIndex("address")
            val dateIndex = it.getColumnIndex("date")
            val simIndex = it.getColumnIndex("sub_id")
            if (bodyIndex != -1 && simIndex != -1) {
                while (cursor.moveToNext()) {
                    val body = cursor.getString(bodyIndex)
                    val sender = cursor.getString(senderIndex)
                    val timeStamp = cursor.getLong(dateIndex)
                    val simSubId = cursor.getInt(simIndex)
                    val simSlot = subscriptionIdFetcherUseCase.getSlotFromSubId(simSubId)

                    messagesList.add(
                        RawSmsMessage(
                            message = body,
                            sender = sender,
                            simSlot = simSlot,
                            timestamp = timeStamp
                        )
                    )
                }
            } else {
                Log.d(TAG, "required parameter is null. Cannot query messages")
            }
        }

        return messagesList
    }
}