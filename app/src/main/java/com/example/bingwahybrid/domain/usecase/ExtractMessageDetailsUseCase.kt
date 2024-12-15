package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.model.SmsMessage
import com.example.bingwahybrid.domain.services.interfaces.MessageExtractor
import javax.inject.Inject
import javax.inject.Named

class ExtractMessageDetailsUseCase @Inject constructor(
    @Named("mpesaMessageExtractor") private val messageExtractor: MessageExtractor,
    @Named("tillMessageExtractor") private val tillMessageExtractor: MessageExtractor
) {
    operator fun invoke(message: String): SmsMessage{
        val smsMessage = if(message.contains("Confirmed.on")){
            Log.d("ExtractMessageUseCase", "Extracting as till message")
            tillMessageExtractor.extractDetails(message)
        } else {
            Log.d("ExtractMessageUseCase", "Extracting as Mpesa message")
            messageExtractor.extractDetails(message)
        }
        return smsMessage
    }
}