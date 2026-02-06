package com.example.bingwahybrid.domain.services.socket

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.bingwahybrid.R
import com.example.bingwahybrid.domain.services.SocketService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class SocketForegroundService : Service() {

    @Inject
    lateinit var socketService: SocketService

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        when (intent?.action) {
            ACTION_CONNECT -> socketService.connect()
            ACTION_DISCONNECT -> socketService.disconnect()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        socketService.disconnect()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentText("Keeping you connected…")
            .setSmallIcon(R.drawable.logo)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        if (manager.getNotificationChannel(CHANNEL_ID) != null) {
            return
        }
        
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

    companion object {
        const val CHANNEL_ID = "socket_channel"
        const val NOTIFICATION_ID = 1002
        const val ACTION_CONNECT = "com.example.bingwahybrid.CONNECT"
        const val ACTION_DISCONNECT = "com.example.bingwahybrid.DISCONNECT"
    }
}