package com.onebingwa.app.kubelet.infrastructure

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.onebingwa.app.MainActivity
import com.onebingwa.app.R
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.centrifugo.application.ports.inbound.CentrifugoPort
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.successpatterns.infrastructure.reconcile.SuccessPatternReconcileLoop
import com.onebingwa.app.offers.infrastructure.reconcile.ClusterOffersReconcileLoop
import com.onebingwa.app.transactions.infrastructure.work.LeaseRenewalController
import com.onebingwa.app.worker.infrastructure.reconcile.ClusterCapabilitiesReconcileLoop
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Foreground service that owns Centrifugo connect/reconnect so the kubelet
 * can report status and accept command-driven work while this device is online.
 */
@AndroidEntryPoint
class KubeletService : Service() {

    @Inject
    lateinit var centrifugoPort: CentrifugoPort

    @Inject
    lateinit var workerCredentials: WorkerCredentialPort

    @Inject
    lateinit var successPatternReconcileLoop: SuccessPatternReconcileLoop

    @Inject
    lateinit var leaseRenewalController: LeaseRenewalController

    @Inject
    lateinit var clusterOffersReconcileLoop: ClusterOffersReconcileLoop

    @Inject
    lateinit var clusterCapabilitiesReconcileLoop: ClusterCapabilitiesReconcileLoop

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var statusJob: Job? = null
    private var successPatternJob: Job? = null
    private var leaseRenewalJob: Job? = null
    private var clusterOffersJob: Job? = null
    private var clusterCapabilitiesJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        createNotificationChannel()
        promoteToForeground(buildNotification("Connecting…"))
        observeConnectionStatus()
        successPatternJob = successPatternReconcileLoop.start(serviceScope)
        leaseRenewalJob = leaseRenewalController.start(serviceScope)
        clusterOffersJob = clusterOffersReconcileLoop.start(serviceScope)
        clusterCapabilitiesJob = clusterCapabilitiesReconcileLoop.start(serviceScope)
        serviceScope.launch { ensureCentrifugoConnected() }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        promoteToForeground(
            buildNotification(statusTextFor(centrifugoPort.connectionState.value)),
        )
        serviceScope.launch { ensureCentrifugoConnected() }
        return START_STICKY
    }

    override fun onDestroy() {
        clusterCapabilitiesJob?.cancel()
        clusterOffersJob?.cancel()
        leaseRenewalJob?.cancel()
        successPatternJob?.cancel()
        statusJob?.cancel()
        serviceScope.cancel()
        runCatching { centrifugoPort.disconnect() }
        isRunning = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private suspend fun ensureCentrifugoConnected() {
        if (!workerCredentials.hasWorkerCredential()) {
            updateNotification("Scan a group QR to go online")
            return
        }
        runCatching {
            centrifugoPort.connect()
        }.onFailure { e ->
            Log.e(TAG, "Centrifugo connect failed", e)
            updateNotification("Connection error")
        }
    }

    private fun observeConnectionStatus() {
        statusJob?.cancel()
        statusJob = serviceScope.launch {
            centrifugoPort.connectionState.collectLatest { state ->
                updateNotification(statusTextFor(state))
            }
        }
    }

    private fun statusTextFor(state: ConnectionState): String = when (state) {
        ConnectionState.CONNECTED -> "Online"
        ConnectionState.CONNECTING -> "Connecting…"
        ConnectionState.DISCONNECTED,
        ConnectionState.ERROR,
        -> "Reconnecting…"
    }

    private fun updateNotification(content: String) {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        manager.notify(NOTIFICATION_ID, buildNotification(content))
    }

    private fun promoteToForeground(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(content: String): Notification {
        val launch = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pending = PendingIntent.getActivity(
            this,
            0,
            launch,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("OneBingwa")
            .setContentText(content)
            .setSmallIcon(R.drawable.logo)
            .setContentIntent(pending)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setGroup(NOTIFICATION_GROUP)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "OneBingwa kubelet",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Keeps this device online for group commands"
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
        }
        getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }

    companion object {
        private const val TAG = "KubeletService"
        const val CHANNEL_ID = "ONE_BINGWA_KUBELET"
        const val NOTIFICATION_GROUP = "onebingwa"
        private const val NOTIFICATION_ID = 10

        @Volatile
        var isRunning: Boolean = false
            private set

        fun start(context: Context) {
            ContextCompat.startForegroundService(
                context.applicationContext,
                Intent(context.applicationContext, KubeletService::class.java),
            )
        }

        fun stop(context: Context) {
            context.applicationContext.stopService(
                Intent(context.applicationContext, KubeletService::class.java),
            )
        }
    }
}
