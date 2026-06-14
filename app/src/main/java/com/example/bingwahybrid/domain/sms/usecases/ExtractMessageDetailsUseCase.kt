package com.example.bingwahybrid.domain.sms.usecases

import android.util.Log
import androidx.navigation.Navigator
import com.example.bingwahybrid.domain.sms.enums.SmsType
import com.example.bingwahybrid.domain.sms.model.SmsMessage
import com.example.bingwahybrid.domain.sms.messageextractor.MessageExtractor
import com.example.bingwahybrid.domain.sms.utils.getSmsType
import javax.inject.Inject
import javax.inject.Named

private const val TAG = "ExtractMessageUseCase"

class ExtractMessageDetailsUseCase @Inject constructor(
    @Named("mpesaMessageExtractor") private val mpesaMessageExtractor: MessageExtractor,
    @Named("tillMessageExtractor") private val tillMessageExtractor: MessageExtractor,
    @Named("payBillMessageExtractor") private val payBillMessageExtractor: MessageExtractor,
    @Named("siteLinkMessageExtractor") private val siteLinkMessageExtractor: MessageExtractor,
) {
    operator fun invoke(message: String): SmsMessage {
        try {
            return when (getSmsType(message)) {
                SmsType.MPESA -> {
                    mpesaMessageExtractor.extractDetails(message)
                }

                SmsType.TILL -> {
                    tillMessageExtractor.extractDetails(message)
                }

                SmsType.PAY_BILL -> {
                    payBillMessageExtractor.extractDetails(message)
                }

                SmsType.SITE_LINK -> {
                    siteLinkMessageExtractor.extractDetails(message)
                }

                SmsType.RECOMMENDATION_TIMEOUT -> {
                    tillMessageExtractor.extractDetails(message)
                }

                SmsType.RECOMMENDATION_EXPIRED -> {
                    tillMessageExtractor.extractDetails(message)
                }

                SmsType.AIRTIME_BALANCE -> {
                    tillMessageExtractor.extractDetails(message)
                }

                SmsType.BINGWA_SOKONI_COMMISSION -> {
                    tillMessageExtractor.extractDetails(message)
                }

                else -> throw Exception("Unknown sms type")
            }

        } catch (e: Exception) {
            Log.e(TAG, "ExtractMessageDetails", e)
            throw e
        }
    }
}
