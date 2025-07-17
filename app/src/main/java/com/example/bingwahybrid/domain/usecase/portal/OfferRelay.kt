package com.example.bingwahybrid.domain.usecase.portal

import android.util.Log
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.repository.OfferRepository
import com.example.bingwahybrid.domain.services.SocketService
import com.example.bingwahybrid.domain.usecase.portal.events.OfferEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import javax.inject.Inject

private const val TAG = "OfferSocketHandler"

inline fun <reified T> List<Any>.getOrNull(index: Int = 0): T? {
    return if (this.size > index && this[index] is T) this[index] as T else null
}


class OfferRelay @Inject constructor(
    private val offerRepository: OfferRepository,
) : SocketRelay {
    private var socketService: SocketService? = null;
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun send(event: OfferEvent) {
        // Handle offer events here
    }

    override fun setup(socketService: SocketService) {
        this.socketService = socketService;
    }

    override fun registerListeners() {
        socketService?.on("offers.sync") { _ ->
            coroutineScope.launch {
                handleSyncOffers()
            }
        }

        socketService?.on("offer.update") { args ->
            coroutineScope.launch {
                handleUpdateOffer(args)
            }
        }

        socketService?.on("offer.delete") { args ->
            coroutineScope.launch {
                handleDeleteOffer(args)
            }
        }
    }

    private suspend fun handleSyncOffers() {
        Log.d(TAG, "Syncing offers...")
        val offers = offerRepository.getAllOffers()
        val offersJsonArray = JSONArray().apply {
            offers.forEach { offer ->
                put(offer.toJson())
            }
        }

        val response = JSONObject().apply {
            put("offers", offersJsonArray)
        }

        socketService?.sendMessage("offers.sync.ack", response)
    }

    private suspend fun handleUpdateOffer(args: List<Any>) {
        val payload = args.getOrNull<JSONObject>() ?: run {
            return
        }

        val offerJson = payload.optJSONObject("offer") ?: run {
            Log.e(TAG, "Key 'offer' missing in JSONObject")
            return
        }

        try {
            val offer = Offer.fromJson(offerJson)
            val updatedOffer = offerRepository.updateOffer(offer)
            val response = JSONObject().apply {
                put("offer", updatedOffer.toJson())
            }

            socketService?.sendMessage("offer.update.ack", response)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating offer: ${e.message}", e)
        }
    }

    private suspend fun handleDeleteOffer(args: List<Any>) {
        val offerIdString: String = args.getOrNull<String>() ?: run {
            return
        }

        try {
            val offerId = UUID.fromString(offerIdString)
            offerRepository.deleteOfferById(offerId)
            val response = JSONObject().apply {
                put("offerId", offerId.toString())
                put("success", "true")
            }

            socketService?.sendMessage("offer.delete.ack", response)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting offer: ${e.message}", e)
        }
    }

    override fun unregisterListeners() {
        socketService?.off("offers.sync")
        socketService?.off("offer.update")
        socketService?.off("offer.delete")
    }
}

