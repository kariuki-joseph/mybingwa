package com.example.bingwahybrid.infrastructure.messaging.handlers

import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.messaging.model.DeviceMessage
import com.example.bingwahybrid.domain.messaging.repository.MessagingRepository
import com.example.bingwahybrid.domain.sms.model.SmsSender
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.security.DeviceIdProvider
import com.example.bingwahybrid.domain.sms.dispatcher.SmsDispatcher
import com.example.bingwahybrid.domain.sms.fingerprinting.SmsFingerprintGenerator
import com.example.bingwahybrid.domain.sms.model.SmsContext
import com.example.bingwahybrid.domain.sms.usecases.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.infrastructure.messaging.handlers.contract.FcmMessageHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionReceivedHandler @Inject constructor(
    private val smsDispatcher: SmsDispatcher,
    private val messagingRepository: MessagingRepository,
    private val deviceIdProvider: DeviceIdProvider,
    private val settingsRepository: SettingsRepository,
    private val linkedDevicesRepository: LinkedDevicesRepository,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
    private val smsFingerprintGenerator: SmsFingerprintGenerator
) : FcmMessageHandler {
    val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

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

        ack(message)
        return false
    }

    private fun ack(originalMessage: DeviceMessage) {
        scope.launch {
            try {
                val connectId =
                    settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

                val deviceId = deviceIdProvider.getDeviceId()

                val destinationFcmToken =
                    linkedDevicesRepository.getDevice(originalMessage.source.deviceId)?.fcmToken
                        ?: return@launch

                val mpesaCode = try {
                    extractMessageDetailsUseCase(
                        message = originalMessage.payload["mpesaMessage"].toString(),
                    ).mpesaCode
                } catch (e: Exception) {
                    null
                } ?: return@launch

                val ackMessage = DeviceMessage.Builder()
                    .event("transaction.received.ack")
                    .source(deviceId, connectId)
                    .destination(originalMessage.source.deviceId)
                    .addPayload("mpesaCode", mpesaCode)
                    .build()

                messagingRepository.sendMessageToDevice(
                    destinationFcmToken,
                    ackMessage
                )
            } catch (_: Exception) {
            }
        }
    }
}