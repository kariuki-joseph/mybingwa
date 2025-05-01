package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.SmsType
import com.example.bingwahybrid.domain.model.SmsMessage
import com.example.bingwahybrid.domain.services.interfaces.MessageExtractor
import com.example.bingwahybrid.domain.utils.getSmsType
import javax.inject.Inject
import javax.inject.Named

private const val TAG = "ExtractMessageUseCase"

class ExtractMessageDetailsUseCase @Inject constructor(
    @Named("mpesaMessageExtractor") private val messageExtractor: MessageExtractor,
    @Named("tillMessageExtractor") private val tillMessageExtractor: MessageExtractor,
    @Named("siteLinkMessageExtractor") private val siteLinkMessageExtractor: MessageExtractor,
) {
    operator fun invoke(message: String): SmsMessage {
        try {
            return when (getSmsType(message)) {
                SmsType.TILL -> {
                    Log.d(TAG, "Extracting as Till message")
                    tillMessageExtractor.extractDetails(message)
                }

                SmsType.MPESA -> {
                    Log.d(TAG, "Extracting as Mpesa message")
                    messageExtractor.extractDetails(message)
                }

                SmsType.SITE_LINK -> {
                    Log.d(TAG, "Extracting as SiteLink message")
                    siteLinkMessageExtractor.extractDetails(message)
                }

                SmsType.RECOMMENDATION_TIMEOUT -> {
                    Log.d(TAG, "Extracting as Recommendation Timeout message")
                    tillMessageExtractor.extractDetails(message)
                }

                SmsType.RECOMMENDATION_EXPIRED -> {
                    Log.d(TAG, "Extracting as Recommendation Expired message")
                    tillMessageExtractor.extractDetails(message)
                }

                SmsType.AIRTIME_BALANCE -> {
                    Log.d(TAG, "Extracting as Airtime Balance")
                    tillMessageExtractor.extractDetails(message)
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "ExtractMessageDetails", e)
            throw e
        }
    }
}
