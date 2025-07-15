package com.example.bingwahybrid.domain.usecase.portal

import android.util.Log
import com.example.bingwahybrid.domain.services.SocketService
import com.example.bingwahybrid.domain.usecase.portal.events.OfferEvent
import javax.inject.Inject

private const val TAG = "OfferSocketHandler"

class OfferRelay @Inject constructor() : SocketRelay {
    private var socketService: SocketService? = null;

    fun send(event: OfferEvent) {
        // Handle offer events here
        Log.d("OfferRelay", "Handling offer event: $event")
    }

    override fun setup(socketService: SocketService) {
        this.socketService = socketService;
    }

    override fun registerListeners() {
        Log.d(TAG, "Registering Offer Socket Handlers")
    }

    override fun unregisterListeners() {
        Log.d(TAG, "Unregistering Offer Socket Handlers")
    }
}