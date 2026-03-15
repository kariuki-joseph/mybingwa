package com.example.bingwahybrid.infrastructure.socket.services

import android.app.ForegroundServiceStartNotAllowedException
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.bingwahybrid.R
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.infrastructure.socket.workers.manager.SocketWorkManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SocketForegroundService : Service() {

    @Inject
    lateinit var socketService: SocketService

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        try {
            val flags = getForegroundServiceFlags()
            if (flags != null) {
                startForeground(NOTIFICATION_ID, buildNotification(), flags)
            } else {
                startForeground(NOTIFICATION_ID, buildNotification())
            }
        } catch (e: Exception) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && e is ForegroundServiceStartNotAllowedException
            ) {
                Log.w(TAG, "Foreground start not allowed: ${e.message}")
            } else {
                Log.e(TAG, "Unexpected error starting foreground service: ${e.message}", e)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CONNECT -> {
                socketService.connect()
            }

            ACTION_DISCONNECT -> {
                socketService.disconnect()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }

        return START_STICKY
    }

    override fun onDestroy() {
        try {
            socketService.disconnect()
        } catch (_: Exception) {
        }
        
        stopForeground(STOP_FOREGROUND_REMOVE)

        SocketWorkManager.scheduleSocketRestart(applicationContext)

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Socket Service")
            .setContentText("Keeping you connected…")
            .setSmallIcon(R.drawable.logo)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Socket Connection",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Keeps the socket connection alive"
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun getForegroundServiceFlags(): Int? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING or
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        } else {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        }
    }

    companion object {
        const val TAG = "SocketForegroundService"
        const val CHANNEL_ID = "socket_channel"
        const val NOTIFICATION_ID = 1002
        const val ACTION_CONNECT = "com.example.bingwahybrid.CONNECT"
        const val ACTION_DISCONNECT = "com.example.bingwahybrid.DISCONNECT"
    }
}