package com.example.bingwahybrid.domain.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.bingwahybrid.R
import com.example.bingwahybrid.domain.enums.SocketEvent
import com.example.bingwahybrid.domain.model.SmsSender
import com.example.bingwahybrid.domain.usecase.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.domain.usecase.ReadMpesaMessagesUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

private const val TAG = "SmsProcessingService"

@AndroidEntryPoint
class SmsProcessingService : Service() {
    companion object {
        const val CHANNEL_ID = "BingwaHybridServiceChannel"
    }

    @Inject
    lateinit var smsProcessor: SmsProcessor

    @Inject
    lateinit var socketService: SocketService

    @Inject
    lateinit var extractMessageDetailsUseCase: ExtractMessageDetailsUseCase

    @Inject
    lateinit var readMpesaMessagesUseCase: ReadMpesaMessagesUseCase

    private val serviceScope = CoroutineScope(Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        listenForWebsocketMessages()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showNotification("Waiting", "Waiting for new sms")

        intent?.getStringExtra("message")?.let { message ->
            val sender = intent.getStringExtra("sender") ?: ""
            val simSlot = intent.getIntExtra("simSlot", -1)
            showNotification("Processing", "Processing SMS from $sender")
            serviceScope.launch {
                smsProcessor.processMessage(message, sender, simSlot)
                showNotification("Waiting", "Waiting for new sms")

                // re-scan missed M-Pesa messages
                readMpesaMessagesUseCase(10).forEach { msg ->
                    smsProcessor.processMessage(msg.message, msg.sender, msg.simSlot)
                }
            }
        }

        return START_STICKY
    }

    private fun showNotification(title: String, content: String) {
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.logo)
            .build()
        startForeground(1, notification)
    }


    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Bingwa Hybrid SMS Listening Service",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }

    private fun listenForWebsocketMessages() {
        socketService.on(SocketEvent.EVENT_NEW_MESSAGE.name) { args ->
            if (args.isNotEmpty()) {
                serviceScope.launch {
                    try {
                        val jsonData = args[0]

                        if (jsonData is JSONObject) {
                            val message = jsonData.optString("message", "")
                            val sender = SmsSender.HYBRID_CONNECT
                            val simSlot = 1

                            Log.d(
                                TAG,
                                "New HybridConnect Message: $sender, Message: ${message.take(30)}..."
                            )
                            smsProcessor.processMessage(message, sender, simSlot)

                            val mpesaCode = extractMessageDetailsUseCase(message).mpesaCode
                            val response = JSONObject().apply {
                                put("mpesaCode", mpesaCode)
                            }
                            socketService.sendMessage(SocketEvent.EVENT_ACK_MESSAGE.name, response)
                        } else {
                            Log.e(
                                TAG,
                                "Received unexpected WebSocket data type: ${jsonData.javaClass}"
                            )
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, e.message, e)
                    }
                }
            }
        }
    }
}