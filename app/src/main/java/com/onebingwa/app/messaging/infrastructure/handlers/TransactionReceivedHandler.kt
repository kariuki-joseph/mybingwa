package com.onebingwa.app.messaging.infrastructure.handlers

import com.onebingwa.app.messaging.domain.model.DeviceMessage
import com.onebingwa.app.sms.domain.model.SmsSender
import com.onebingwa.app.sms.domain.dispatcher.SmsDispatcher
import com.onebingwa.app.sms.domain.fingerprinting.SmsFingerprintGenerator
import com.onebingwa.app.sms.domain.model.SmsContext
import com.onebingwa.app.messaging.infrastructure.handlers.contract.FcmMessageHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionReceivedHandler @Inject constructor(
    private val smsDispatcher: SmsDispatcher,
    private val smsFingerprintGenerator: SmsFingerprintGenerator
) : FcmMessageHandler {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun getSupportedEvents(): Set<String> = setOfNotNull("transaction.received")

    override fun handleMessage(message: DeviceMessage): Boolean {
        try {
            val mpesaMessage = message.payload["mpesaMessage"]?.toString() ?: return false
            val sender = SmsSender.HYBRID_CONNECT
            val simSlot = 1

            scope.launch {
                try {
                    val fingerprint =
                        smsFingerprintGenerator.forMessage(message = mpesaMessage, sender = sender)

                    val context = SmsContext(
                        message = mpesaMessage,
                        sender = sender,
                        simSlot = simSlot,
                        fingerprint = fingerprint
                    )
                    smsDispatcher.dispatch(context)
                } catch (_: Exception) {
                }
            }
        } catch (_: Exception) {
        }

        return false
    }
}
