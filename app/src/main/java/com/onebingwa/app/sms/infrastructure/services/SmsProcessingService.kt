package com.onebingwa.app.sms.infrastructure.services

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.onebingwa.app.sms.domain.dispatcher.SmsDispatcher
import com.onebingwa.app.sms.domain.fingerprinting.SmsFingerprintGenerator
import com.onebingwa.app.sms.domain.model.SmsContext
import com.onebingwa.app.sms.domain.usecases.ReadMpesaMessagesUseCase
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
        @Volatile
        var isRunning = false
    }

    @Inject
    lateinit var fingerprintGenerator: SmsFingerprintGenerator

    @Inject
    lateinit var smsDispatcher: SmsDispatcher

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
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.getStringExtra("message")?.let { message ->
            val sender = intent.getStringExtra("sender") ?: ""
            val simSlot = intent.getIntExtra("simSlot", -1)
            val subId = intent.getIntExtra("subscriptionId", -1)
            val timestamp = intent.getLongExtra("timestamp", System.currentTimeMillis())

            serviceScope.launch {
                try {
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
                } finally {
                    // Only stop if no newer SMS startCommand arrived.
                    stopSelf(startId)
                }
            }
        } ?: stopSelf(startId)

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        messagesToRead = 0
    }
}
