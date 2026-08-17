package com.onebingwa.app.centrifugo.infrastructure.adapter

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.SystemClock
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "Centrifugo.NetworkMonitor"
private const val NOTIFY_DEBOUNCE_MS = 1_000L

@Singleton
class NetworkReconnectMonitor @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    @Volatile
    private var listener: (() -> Unit)? = null

    @Volatile
    private var registered = false

    private val notifyLock = Any()
    private var lastNotifyAtMs = 0L

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            Log.i(TAG, "Network available")
            notifyNetworkAvailable()
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            if (networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            ) {
                Log.i(TAG, "Network validated")
                notifyNetworkAvailable()
            }
        }
    }

    private fun notifyNetworkAvailable() {
        val now = SystemClock.elapsedRealtime()
        synchronized(notifyLock) {
            if (now - lastNotifyAtMs < NOTIFY_DEBOUNCE_MS) return
            lastNotifyAtMs = now
        }
        listener?.invoke()
    }

    fun start(onNetworkAvailable: () -> Unit) {
        listener = onNetworkAvailable
        if (registered) return
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        try {
            connectivityManager.registerNetworkCallback(request, callback)
            registered = true
            Log.i(TAG, "Network callback registered")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register network callback", e)
        }
    }

    fun stop() {
        listener = null
        if (!registered) return
        try {
            connectivityManager.unregisterNetworkCallback(callback)
        } catch (_: Exception) {
        }
        registered = false
        synchronized(notifyLock) {
            lastNotifyAtMs = 0L
        }
        Log.i(TAG, "Network callback unregistered")
    }
}
