package com.example.bingwahybrid.infrastructure.hybridconnect.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.net.InetAddress
import java.net.Socket
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton
import javax.net.SocketFactory

/**
 * Tracks an active Wi‑Fi [Network] for Hybrid Connect only. Sockets created through
 * [wifiSocketFactory] are bound to that network so traffic does not fall through to cellular
 * when Wi‑Fi has no default internet route.
 */
@Singleton
class HybridConnectWifiNetworkBinder @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val appContext = context.applicationContext
    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val wifiNetwork = AtomicReference<Network?>(null)

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            wifiNetwork.set(network)
        }

        override fun onLost(network: Network) {
            wifiNetwork.compareAndSet(network, null)
        }
    }

    init {
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()
        connectivityManager.registerNetworkCallback(request, callback)
        seedActiveWifiIfConnected()
    }

    private fun seedActiveWifiIfConnected() {
        val active = connectivityManager.activeNetwork ?: return
        val caps = connectivityManager.getNetworkCapabilities(active) ?: return
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            wifiNetwork.compareAndSet(null, active)
        }
    }

    fun wifiSocketFactory(): SocketFactory = WifiBoundSocketFactory(this)

    internal fun requireWifiSocketFactory(): SocketFactory {
        val network = wifiNetwork.get()
            ?: throw IOException(
                "Hybrid Connect requires Wi‑Fi. Connect to the same Wi‑Fi as your device and try again.",
            )
        return network.socketFactory
    }
}

private class WifiBoundSocketFactory(
    private val binder: HybridConnectWifiNetworkBinder,
) : SocketFactory() {
    private fun delegate(): SocketFactory = binder.requireWifiSocketFactory()

    override fun createSocket(): Socket = delegate().createSocket()

    override fun createSocket(host: String, port: Int): Socket =
        delegate().createSocket(host, port)

    override fun createSocket(
        host: String,
        port: Int,
        localHost: InetAddress,
        localPort: Int
    ): Socket =
        delegate().createSocket(host, port, localHost, localPort)

    override fun createSocket(host: InetAddress, port: Int): Socket =
        delegate().createSocket(host, port)

    override fun createSocket(
        address: InetAddress,
        port: Int,
        localAddress: InetAddress,
        localPort: Int,
    ): Socket = delegate().createSocket(address, port, localAddress, localPort)
}
