package com.example.bingwahybrid.domain.portal

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.portal.events.OfferEvent
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.socket.SocketService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "OfferSocketHandler"

inline fun <reified T> List<Any>.getOrNull(index: Int = 0): T? {
    return if (this.size > index && this[index] is T) this[index] as T else null
}


@Singleton
class OfferRelay @Inject constructor(
    private val offerRepository: OfferRepository,
    private val settingsRepository: SettingsRepository,
) : SocketRelay {
    private var socketService: SocketService? = null;
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private fun isPortalActive(): Boolean {
        return settingsRepository.hybridPortalActive.value
    }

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
        if (!isPortalActive()) {
            return
        }

        val offers = offerRepository.getAllOffers()
        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

        val offersJsonArray = JSONArray().apply {
            offers.forEach { offer ->
                put(offer.toJson())
            }
        }

        val response = JSONObject().apply {
            put("device", currentConnectId)
            put("offers", offersJsonArray)
        }

        socketService?.sendMessage("offers.sync.ack", response)
    }

    private suspend fun handleUpdateOffer(args: List<Any>) {
        if (!isPortalActive()) {
            return
        }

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
            val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

            val response = JSONObject().apply {
                put("device", currentConnectId)
                put("offer", updatedOffer.toJson())
            }

            socketService?.sendMessage("offer.update.ack", response)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating offer: ${e.message}", e)
        }
    }

    private suspend fun handleDeleteOffer(args: List<Any>) {
        if (!isPortalActive()) {
            return
        }

        val offerIdString: String = args.getOrNull<String>() ?: run {
            return
        }

        try {
            val offerId = UUID.fromString(offerIdString)
            offerRepository.deleteOfferById(offerId)
            val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

            val response = JSONObject().apply {
                put("device", currentConnectId)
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
