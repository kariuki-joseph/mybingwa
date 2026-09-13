package com.onebingwa.app.transactions.engine

import android.app.Service
import android.content.Intent
import android.os.IBinder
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

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        processQueue()
    }

    private fun processQueue() {
        if (isProcessingQueue) return
        isProcessingQueue = true

        serviceScope.launch {
            while (isActive) {
                val nextTransaction = ongoingTransactionsRepository.peekNext()

                if (nextTransaction == null) {
                    stopSelf()
                    return@launch
                }

                if (appControl.appState.value != AppState.STATE_RUNNING && nextTransaction.type !in allowedWhenNotRunning) {
                    delay(1000)
                    continue
                }

                val transaction = ongoingTransactionsRepository.pollNext() ?: continue
                withContext(Dispatchers.IO) {
                    var pipelineResults: TransactionContext? = null
                    try {
                        mutex.lock()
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
        processQueue()
        return START_NOT_STICKY
    }
}
