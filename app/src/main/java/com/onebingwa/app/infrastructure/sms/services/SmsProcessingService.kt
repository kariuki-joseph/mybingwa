package com.onebingwa.app.infrastructure.sms.services


import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.onebingwa.app.MainActivity
import com.onebingwa.app.R
import com.onebingwa.app.domain.hybridconnect.OnHybridConnectMessageListener
import com.onebingwa.app.domain.sms.dispatcher.SmsDispatcher
import com.onebingwa.app.domain.sms.fingerprinting.SmsFingerprintGenerator
import com.onebingwa.app.domain.sms.model.SmsContext
import com.onebingwa.app.domain.sms.model.SmsSender
import com.onebingwa.app.domain.sms.usecases.ExtractMessageDetailsUseCase
import com.onebingwa.app.domain.sms.usecases.ReadMpesaMessagesUseCase
import com.onebingwa.app.domain.socket.SocketService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import javax.inject.Inject

private const val TAG = "SmsProcessingService"

@AndroidEntryPoint
class SmsProcessingService : Service() {
    companion object {
        const val CHANNEL_ID = "OneBingwaServiceChannel"
        private const val NOTIFICATION_ID = 1

        @Volatile
        var isRunning = false
    }

    @Inject
    lateinit var fingerprintGenerator: SmsFingerprintGenerator

    @Inject
    lateinit var smsDispatcher: SmsDispatcher

    @Inject
    lateinit var socketService: SocketService

    @Inject
    lateinit var onHybridConnectMessageListener: OnHybridConnectMessageListener

    @Inject
    lateinit var extractMessageDetailsUseCase: ExtractMessageDetailsUseCase

    @Inject
    lateinit var readMpesaMessagesUseCase: ReadMpesaMessagesUseCase

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val currentSemaphore = Semaphore(2)
    private val backlogSemaphore = Semaphore(3)

    // Track the number of messages to read, starting from 1 and increasing up to 10
    private var messagesToRead = 0
    private val maxMessagesToRead = 15

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        messagesToRead = 0
        createNotificationChannel()
        promoteToForeground(buildNotification("Waiting for messages"))
        processWebsocketMessages()
        processHybridConnectMessages()
        processSiteLinkMessages()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.getStringExtra("message")?.let { message ->
            val sender = intent.getStringExtra("sender") ?: ""
            val simSlot = intent.getIntExtra("simSlot", -1)
            val subId = intent.getIntExtra("subscriptionId", -1)
            val timestamp = intent.getLongExtra("timestamp", System.currentTimeMillis())

            serviceScope.launch {
                currentSemaphore.withPermit {
                    try {
                        updateProcessingNotification(message)

                        val fingerprint = fingerprintGenerator.forMessage(
                            message = message,
                            sender = sender,
                            timestamp = timestamp
                        )

                        val context = SmsContext(
                            message = message,
                            sender = sender,
                            simSlot = simSlot,
                            subscriptionId = subId,
                            fingerprint = fingerprint
                        )

                        smsDispatcher.dispatch(context)
                    } catch (e: Exception) {
                        Log.e(TAG, e.toString())
                    } finally {
                        showIdleNotification()
                    }
                }

                launch {
                    val messages = readMpesaMessagesUseCase(messagesToRead)
                    val jobs = messages.map { msg ->
                        launch {
                            backlogSemaphore.withPermit {
                                try {
                                    updateProcessingNotification(msg.message)

                                    val fingerprint = fingerprintGenerator.forMessage(
                                        message = msg.message,
                                        sender = msg.sender,
                                        timestamp = msg.timestamp
                                    )

                                    val context = SmsContext(
                                        message = msg.message,
                                        sender = msg.sender,
                                        simSlot = msg.simSlot,
                                        subscriptionId = subId,
                                        fingerprint = fingerprint
                                    )

                                    smsDispatcher.dispatch(context)
                                } catch (e: Exception) {
                                    Log.e(TAG, e.toString())
                                } finally {
                                    showIdleNotification()
                                }
                            }
                        }
                    }

                    jobs.joinAll()

                    if (messagesToRead < maxMessagesToRead) {
                        messagesToRead++
                    }
                }
            }
        }

        return START_STICKY
    }

    private fun processWebsocketMessages() {
        serviceScope.launch {
            try {
                socketService.setOnNewMessageListener { message: String ->
                    serviceScope.launch {
                        try {
                            updateProcessingNotification(message)

                            val fingerprint = fingerprintGenerator.forMessage(
                                message = message,
                                sender = SmsSender.HYBRID_CONNECT
                            )

                            val context = SmsContext(
                                message = message,
                                sender = SmsSender.HYBRID_CONNECT,
                                simSlot = 1,
                                fingerprint = fingerprint
                            )
                            smsDispatcher.dispatch(context)
                        } finally {
                            showIdleNotification()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "processWebsocketMessages", e)
            }
        }
    }

    private fun processHybridConnectMessages() {
        serviceScope.launch {
            try {
                onHybridConnectMessageListener.setOnMessageReceivedListener { message: String ->
                    serviceScope.launch {
                        try {
                            updateProcessingNotification(message)

                            val fingerprint = fingerprintGenerator.forMessage(
                                message = message,
                                sender = SmsSender.HYBRID_CONNECT
                            )

                            val context =
                                SmsContext(
                                    message,
                                    SmsSender.HYBRID_CONNECT,
                                    1,
                                    fingerprint = fingerprint
                                )
                            smsDispatcher.dispatch(context)
                        } finally {
                            showIdleNotification()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "HybridConnectProcessError", e)
            }
        }
    }

    private fun processSiteLinkMessages() {
        serviceScope.launch {
            try {
                socketService.setOnNewSiteLinkMessageListener { _: String, message: String ->
                    serviceScope.launch {
                        try {
                            updateProcessingNotification(message)

                            val details = extractMessageDetailsUseCase(message)

                            val fingerprint = fingerprintGenerator.forMessage(
                                message = details.message,
                                sender = SmsSender.SITELINK
                            )

                            val context = SmsContext(
                                message = details.message,
                                sender = SmsSender.SITELINK,
                                simSlot = 1,
                                fingerprint = fingerprint
                            )

                            smsDispatcher.dispatch(context)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error processing SiteLink message: ${e.toString()}")
                        } finally {
                            showIdleNotification()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "processSiteLinkMessages", e)
            }
        }
    }

    private fun updateProcessingNotification(message: String) {
        val firstName = resolveSenderFirstName(message)
        promoteToForeground(buildNotification("Processing message from $firstName"))
    }

    private fun showIdleNotification() {
        promoteToForeground(buildNotification("Waiting for messages"))
    }

    private fun promoteToForeground(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun resolveSenderFirstName(message: String): String {
        val senderName = try {
            extractMessageDetailsUseCase(message).senderName
        } catch (_: Exception) {
            null
        }
        return firstNameFrom(senderName)
    }

    private fun firstNameFrom(fullName: String?): String {
        val trimmed = fullName?.trim().orEmpty()
        if (trimmed.isEmpty()) return "customer"
        return trimmed.split(Regex("\\s+")).first()
    }

    private fun buildNotification(content: String): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("OneBingwa")
            .setContentText(content)
            .setSmallIcon(R.drawable.logo)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        messagesToRead = 0
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "OneBingwa Message Processing",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows when a payment message is being processed"
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }
}
