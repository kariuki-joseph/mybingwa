package com.onebingwa.app.transactions.engine

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.onebingwa.app.R
import com.onebingwa.app.applifecycle.domain.interfaces.AppControl
import com.onebingwa.app.transactions.engine.pipeline.TransactionPipeline
import com.onebingwa.app.transactions.engine.pipeline.chains.FailureChain
import com.onebingwa.app.transactions.engine.pipeline.chains.PostProcessingChain
import com.onebingwa.app.transactions.engine.pipeline.chains.TimeoutChain
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.domain.model.TransactionContext
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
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

private const val CHANNEL_ID = "ONE_BINGWA_DIALER_SERVICE"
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

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        createNotificationChannel()
        showIdleNotification()
        processQueue()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "OneBingwa Dialer Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows when a transaction is being processed"
            enableVibration(false)
            setSound(null, null)
            enableLights(false)
            setShowBadge(false)
        }

        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }

    private fun showNotification(content: String) {
        val notification: Notification =
            NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("OneBingwa")
                .setContentText(content)
                .setSmallIcon(R.drawable.logo)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .build()
        promoteToForeground(notification)
    }

    private fun promoteToForeground(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_PHONE_CALL
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun showIdleNotification() {
        showNotification("Waiting for transactions")
    }

    private fun firstNameFrom(fullName: String?): String {
        val trimmed = fullName?.trim().orEmpty()
        if (trimmed.isEmpty()) return "customer"
        return trimmed.split(Regex("\\s+")).first()
    }

    private fun processQueue() {
        if (isProcessingQueue) return
        isProcessingQueue = true

        serviceScope.launch {
            while (isActive) {
                val nextTransaction = ongoingTransactionsRepository.peekNext()

                if (nextTransaction == null) {
                    if (!hasShownStandByMode) {
                        showIdleNotification()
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
                        val firstName = firstNameFrom(transaction.customer.name)
                        showNotification("Processing message from $firstName")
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
        TransactionType.DRY_RUN,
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
        if (!hasShownStandByMode) {
            showIdleNotification()
        }
        return START_STICKY
    }
}
