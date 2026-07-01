package com.example.bingwahybrid.infrastructure.sms.services


import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.bingwahybrid.MainActivity
import com.example.bingwahybrid.R
import com.example.bingwahybrid.domain.hybridconnect.OnHybridConnectMessageListener
import com.example.bingwahybrid.domain.sms.model.SmsContext
import com.example.bingwahybrid.domain.sms.model.SmsSender
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.domain.sms.dispatcher.SmsDispatcher
import com.example.bingwahybrid.domain.sms.fingerprinting.SmsFingerprintGenerator
import com.example.bingwahybrid.domain.sms.usecases.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.domain.sms.usecases.ReadMpesaMessagesUseCase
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
        const val CHANNEL_ID = "BingwaHybridServiceChannel"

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
    private val notificationList = listOf(
        "You bring the connection. We power the platform.",
        "You move the bundles. We move with you.",
        "Where others see airtime, you see opportunity.",
        "You're not just in the game—you're setting the pace.",
        "Your sales. Your network. Your momentum.",
        "Built for the bold. Powered by Bingwa Sokoni.",
        "You keep the market moving. We keep it seamless.",
        "Every bundle tells a story—and yours is premium.",
        "Connected. Consistent. In control.",
        "This isn't side hustle energy. This is leadership."
    )

    private val appRunningNotificationDelay: Long = 1000 * 60 * 3
    private val handler = Handler(Looper.getMainLooper())

    // Track the number of messages to read, starting from 1 and increasing up to 10
    private var messagesToRead = 0
    private var messageIndex = 0
    private val maxMessagesToRead = 15

    private val notificationRunnable = object : Runnable {
        override fun run() {
            val message = notificationList[messageIndex % notificationList.size]
            showNotification("Bingwa Hybrid", message)
            messageIndex++
            handler.postDelayed(this, appRunningNotificationDelay)
        }
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        messagesToRead = 0
        createNotificationChannel()
        processWebsocketMessages()
        processHybridConnectMessages()
        processSiteLinkMessages()
        handler.post(notificationRunnable)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showNotification("Waiting", "Waiting for new sms")

        intent?.getStringExtra("message")?.let { message ->
            val sender = intent.getStringExtra("sender") ?: ""
            val simSlot = intent.getIntExtra("simSlot", -1)
            val subId = intent.getIntExtra("subscriptionId", -1)
            val timestamp = intent.getLongExtra("timestamp", System.currentTimeMillis())

            serviceScope.launch {
                currentSemaphore.withPermit {
                    try {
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
                    }
                }

                launch {
                    val messages = readMpesaMessagesUseCase(messagesToRead)
                    val jobs = messages.map { msg ->
                        launch {
                            backlogSemaphore.withPermit {
                                try {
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
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "processSiteLinkMessages", e)
            }
        }
    }

    private fun showNotification(title: String, content: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.logo)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setOngoing(true) // Make notification persistent
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        startForeground(1, notification)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        handler.removeCallbacks(notificationRunnable)
        messagesToRead = 0
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Bingwa Hybrid SMS Listening Service",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setShowBadge(true)
            enableLights(true)
            enableVibration(false)
            setSound(null, null)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }
}
