package com.example.bingwahybrid.domain.engine

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.bingwahybrid.R
import com.example.bingwahybrid.domain.engine.pipeline.TransactionPipeline
import com.example.bingwahybrid.domain.engine.pipeline.chains.FailureChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.TimeoutChain
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.PriorityBlockingQueue
import javax.inject.Inject

private const val TAG = "UssdDialerService"
private const val CHANNEL_ID = "BINGWA_HYBRID_DIALER_SERVICE"
private const val NOTIFICATION_ID = 2

@AndroidEntryPoint
class NewUssdDialerService : Service() {

    companion object {
        @Volatile
        var isRunning = false
    }

    // Injected dependencies
    @Inject
    lateinit var transactionRepository: TransactionRepository

    @Inject
    lateinit var appControl: AppControl

    // Pipeline and Executors
    @Inject
    lateinit var transactionPipeline: TransactionPipeline
    @Inject
    lateinit var failureChain: FailureChain
    @Inject
    lateinit var timeoutChain: TimeoutChain

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val mutex = Mutex()
    private var isProcessingQueue = false
    private var hasShownStandByMode = false
    private var lastProcessedTransactionTime: Long? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        createNotificationChannel()
        processQueue()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Bingwa Hybrid Dialer Service",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            enableVibration(false)
            setSound(null, null)
            enableLights(false)
        }

        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }

    private fun showNotification(title: String, content: String, time: Long? = null) {
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setWhen(time ?: System.currentTimeMillis())
            .setShowWhen(true)
            .setSmallIcon(R.drawable.logo)
            .build()
        startForeground(NOTIFICATION_ID, notification)
    }

    private fun processQueue() {
        if (isProcessingQueue) return
        isProcessingQueue = true

        serviceScope.launch {
            val transactionQueue: PriorityBlockingQueue<Transaction> =
                transactionRepository.transactionQueue

            while (isActive) {
                val nextTransaction = transactionQueue.peek()

                if (nextTransaction == null) {
                    if (!hasShownStandByMode) {
                        showNotification(
                            "StandBy Mode",
                            "All transactions have been processed",
                            time = lastProcessedTransactionTime
                        )
                        hasShownStandByMode = true
                    }
                    delay(900)
                    continue
                }

                if (nextTransaction.type != TransactionType.QUICK_DIAL &&
                    appControl.appState.value != AppState.STATE_RUNNING
                ) {
                    delay(1000)
                    continue
                }

                val transaction = transactionQueue.poll() ?: continue
                Log.d(TAG, "New one is now the Kingggggg: ${transaction.id}")
                hasShownStandByMode = false
                withContext(Dispatchers.IO) {
                    try {
                        mutex.lock()
                        showNotification("Processing", "Processing transaction")
                        withTimeoutOrNull(transaction.offer?.ussdTimeoutMillis ?: 40_000L) {
                            Log.d(TAG, "Processing transaction inside a mutex: ${transaction.id}")
                            Log.d("Current Queue Size", transactionQueue.size.toString())
                            transactionPipeline.execute(transaction)
                        } ?: run {
                            timeoutChain.proceed(transaction)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to process transaction", e)
                        failureChain.proceed(transaction.copy(responseMessage = "Unexpected error: ${e.message}"))
                    } finally {
                        if (mutex.isLocked) {
                            mutex.unlock()
                        }
                        lastProcessedTransactionTime = System.currentTimeMillis()
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        isRunning = false
        isProcessingQueue = false
        Log.d(TAG, "Service Destroyed")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showNotification("Processing", "Processing transaction")
        return START_STICKY
    }
}
