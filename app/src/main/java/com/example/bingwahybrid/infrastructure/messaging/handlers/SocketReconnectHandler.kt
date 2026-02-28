package com.example.bingwahybrid.infrastructure.messaging.handlers

import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.messaging.model.DeviceMessage
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.infrastructure.hybridconnect.utils.ConnectionUtils
import com.example.bingwahybrid.infrastructure.messaging.handlers.contract.FcmMessageHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SocketReconnectHandler"
private const val RECONNECT_SOCKET_EVENT = "reconnect.socket"
private const val RECONNECTION_TIMEOUT_MS = 15_000L

@Singleton
class SocketReconnectHandler @Inject constructor(
    private val socketService: SocketService,
    private val hybridConnectWebSocketClient: HybridConnectWebSocketClient,
    private val linkedDevicesRepository: LinkedDevicesRepository,
    private val settingsRepository: SettingsRepository,
) : FcmMessageHandler {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val reconnectJobs = ConcurrentHashMap<String, Job>()

    override fun getSupportedEvents(): Set<String> {
        return setOf(RECONNECT_SOCKET_EVENT)
    }

    override fun handleMessage(message: DeviceMessage): Boolean {

        val targetDeviceId = message.source.deviceId
        val serverUrl = message.payload["serverUrl"] as? String
        triggerReconnection(targetDeviceId, serverUrl)
        return true
    }

    private fun triggerReconnection(
        targetDeviceId: String,
        serverUrl: String?
    ) {
        scope.launch {
            launch { reconnectSocketIo() }
            launch { reconnectLinkedDevice(targetDeviceId, serverUrl) }
        }
    }

    private fun reconnectSocketIo() {
        try {
            socketService.connect()
        } catch (e: Exception) {
        }
    }

    private fun reconnectLinkedDevice(
        deviceId: String,
        serverUrl: String?
    ) {
        synchronized(reconnectJobs) {
            val existingJob = reconnectJobs[deviceId]
            if (existingJob != null && existingJob.isActive) {
                return
            }

            val reconnectJob = scope.launch {
                try {
                    withTimeout(RECONNECTION_TIMEOUT_MS) {
                        val device = linkedDevicesRepository.getDevice(deviceId)
                            ?: return@withTimeout

                        val normalizedUrl = serverUrl
                            ?.let { ConnectionUtils.normalizeUrl(it) }
                            ?: ConnectionUtils.normalizeUrl(device.url)

                        val connectId = settingsRepository
                            .getSetting(AppSetting.APP_CONNECT_ID)

                        if (connectId.isBlank()) return@withTimeout
                        if (serverUrl.isNullOrBlank()) return@withTimeout

                        linkedDevicesRepository.updateServerUrl(deviceId, normalizedUrl)
                        hybridConnectWebSocketClient.disconnect(deviceId)
                        hybridConnectWebSocketClient.connect(
                            wsUrl = normalizedUrl,
                            deviceId = device.deviceId,
                            autoReconnect = true
                        )
                    }
                } catch (e: TimeoutCancellationException) {
                } catch (e: Exception) {
                } finally {
                    reconnectJobs.remove(deviceId)
                }
            }

            reconnectJobs[deviceId] = reconnectJob
        }
    }
}