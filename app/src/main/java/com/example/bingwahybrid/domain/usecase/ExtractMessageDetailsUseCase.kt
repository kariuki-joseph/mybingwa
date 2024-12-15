package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.SmsType
import com.example.bingwahybrid.domain.model.SmsMessage
import com.example.bingwahybrid.domain.services.interfaces.MessageExtractor
import com.example.bingwahybrid.domain.utils.checkSmsType
import javax.inject.Inject
import javax.inject.Named

class ExtractMessageDetailsUseCase @Inject constructor(
    @Named("mpesaMessageExtractor") private val messageExtractor: MessageExtractor,
    @Named("tillMessageExtractor") private val tillMessageExtractor: MessageExtractor,
    @Named("siteLinkMessageExtractor") private val siteLinkMessageExtractor: MessageExtractor
) {
    operator fun invoke(message: String): SmsMessage {
        return when (checkSmsType(message)) {
            SmsType.TILL -> {
                Log.d("ExtractMessageUseCase", "Extracting as Till message")
                tillMessageExtractor.extractDetails(message)
            }
            SmsType.MPESA -> {
                Log.d("ExtractMessageUseCase", "Extracting as Mpesa message")
                messageExtractor.extractDetails(message)
            }
            SmsType.SITE_LINK -> {
                Log.d("ExtractMessageUseCase", "Extracting as SiteLink message")
                siteLinkMessageExtractor.extractDetails(message)
            }
        }
    }
}
