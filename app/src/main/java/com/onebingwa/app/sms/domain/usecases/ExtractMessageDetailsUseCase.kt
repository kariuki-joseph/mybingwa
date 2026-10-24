package com.onebingwa.app.sms.domain.usecases

import android.util.Log
import com.onebingwa.app.sms.domain.enums.SmsType
import com.onebingwa.app.sms.domain.model.SmsMessage
import com.onebingwa.app.sms.domain.messageextractor.MessageExtractor
import com.onebingwa.app.sms.domain.utils.getSmsType
import javax.inject.Inject
import javax.inject.Named

private const val TAG = "ExtractMessageUseCase"

/**
 * Leftover local classification for SMS that still arrives on the device.
 * Connect/webhook/Daraja ingest extracts and routes on the backend.
 */
class ExtractMessageDetailsUseCase @Inject constructor(
    @Named("mpesaMessageExtractor") private val mpesaMessageExtractor: MessageExtractor,
    @Named("tillMessageExtractor") private val tillMessageExtractor: MessageExtractor,
    @Named("payBillMessageExtractor") private val payBillMessageExtractor: MessageExtractor,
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
