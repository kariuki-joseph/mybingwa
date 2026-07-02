package com.example.bingwahybrid.domain.engine

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.bingwahybrid.R
import com.example.bingwahybrid.domain.app_lifecycle.interfaces.AppControl
import com.example.bingwahybrid.domain.engine.pipeline.TransactionPipeline
import com.example.bingwahybrid.domain.engine.pipeline.chains.FailureChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.PostProcessingChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.TimeoutChain
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.transactions.repository.OngoingTransactionsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

private const val CHANNEL_ID = "BINGWA_HYBRID_DIALER_SERVICE"
private const val NOTIFICATION_ID = 2

@AndroidEntryPoint
class UssdDialerService : Service() {

    companion object {
        @Volatile
        var isRunning = false
    }

    @Inject
    lateinit var ongoingTransactionsRepository: OngoingTransactionsRepository

    @Inject
    lateinit var appControl: AppControl

    @Inject
    lateinit var transactionPipeline: TransactionPipeline

    @Inject
    lateinit var failureChain: FailureChain

    @Inject
    lateinit var timeoutChain: TimeoutChain

    @Inject
    lateinit var postProcessingChain: PostProcessingChain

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
            CHANNEL_ID, "Bingwa Hybrid Dialer Service", NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            enableVibration(false)
            setSound(null, null)
            enableLights(false)
        }

        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }

    private fun showNotification(title: String, content: String, time: Long? = null) {
        val notification: Notification =
            NotificationCompat.Builder(this, CHANNEL_ID).setContentTitle(title)
                .setContentText(content).setWhen(time ?: System.currentTimeMillis())
                .setShowWhen(true).setSmallIcon(R.drawable.logo).build()
        startForeground(NOTIFICATION_ID, notification)
    }

    private fun processQueue() {
        if (isProcessingQueue) return
        isProcessingQueue = true

        serviceScope.launch {
            while (isActive) {
                val nextTransaction = ongoingTransactionsRepository.peekNext()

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

                if (appControl.appState.value != AppState.STATE_RUNNING && nextTransaction.type !in allowedWhenNotRunning) {
                    delay(1000)
                    continue
                }

                val transaction = ongoingTransactionsRepository.pollNext() ?: continue
                hasShownStandByMode = false
                withContext(Dispatchers.IO) {
                    var pipelineResults: TransactionContext? = null
                    try {
                        mutex.lock()
                        showNotification("Processing", "Processing transaction")
                        pipelineResults =
                            withTimeout(transaction.offer?.ussdTimeoutMillis ?: 40_000L) {
                                transactionPipeline.execute(transaction)
                            }
                    } catch (_: TimeoutCancellationException) {
                        timeoutChain.proceed(transaction)
                    } catch (e: Exception) {
                        failureChain.proceed(
                            transaction.copy(
                                status = TransactionStatus.FAILED,
                                responseMessage = "Unexpected error: ${e.message}"
                            ),
                        )
                    } finally {
                        if (mutex.isLocked) {
                            mutex.unlock()
                        }

                        lastProcessedTransactionTime = System.currentTimeMillis()
                        if (pipelineResults?.stopPipeline != true) {
                            try {
                                val finalTransaction = pipelineResults?.transaction ?: transaction
                                postProcessingChain.proceed(finalTransaction)
                            } catch (_: Exception) {
                            }
                        }
                    }
                }
            }
        }
    }

    private val allowedWhenNotRunning = setOf(
        TransactionType.QUICK_DIAL,
        TransactionType.SUBSCRIPTION_RENEWAL,
        TransactionType.AIRTIME_BALANCE_CHECK,
    )

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        isRunning = false
        isProcessingQueue = false
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showNotification("Processing", "Processing transaction")
        return START_STICKY
    }
}