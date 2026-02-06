package com.example.bingwahybrid.infrastructure.hybridconnect.relay

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "HybridConnectOfferRelay"

@Singleton
class HybridConnectOfferRelay @Inject constructor(
    private val offerRepository: OfferRepository,
    private val settingsRepository: SettingsRepository,
) : HybridConnectRelay {
    private var webSocketClient: HybridConnectWebSocketClient? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private fun isPortalActive(): Boolean {
        return settingsRepository.hybridPortalActive.value
    }

    override fun setup(webSocketClient: HybridConnectWebSocketClient) {
        this.webSocketClient = webSocketClient
    }

    override fun registerListeners() {
        webSocketClient?.onEvent("offers.sync") { message ->
            coroutineScope.launch {
                handleSyncOffers()
            }
        }

        webSocketClient?.onEvent("task.offers.update") { message ->
            coroutineScope.launch {
                handleTaskOffersUpdate(message)
            }
        }
    }

    override fun unregisterListeners() {
        webSocketClient?.offEvent("offers.sync")
        webSocketClient?.offEvent("task.offers.update")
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

        val dataJson = offersJsonArray.toString()
        webSocketClient?.sendMessage(
            event = "offers.sync.ack",
            connectId = currentConnectId,
            data = dataJson
        )
    }

    private suspend fun handleTaskOffersUpdate(message: JsonObject) {
        if (!isPortalActive()) return

        val payload = message.get("payload") ?: return

        val normalizedJson = runCatching {
            when {
                payload.isJsonPrimitive && payload.asJsonPrimitive.isString ->
                    JsonParser.parseString(payload.asString)

                else -> payload
            }
        }.getOrElse {
            Log.e(TAG, "Invalid JSON data in task.offers.update", it)
            return
        }

        when {
            normalizedJson.isJsonArray -> {
                normalizedJson.asJsonArray.forEach { processOfferElement(it) }
            }

            normalizedJson.isJsonObject -> {
                processOfferElement(normalizedJson)
            }
        }
    }

    private suspend fun processOfferElement(element: JsonElement) {
        if (!element.isJsonObject) return
        runCatching {
            val jsonObject = JSONObject(element.asJsonObject.toString())
            Offer.fromJson(jsonObject)
        }.onSuccess { offer ->
            offerRepository.updateOffer(offer)
        }.onFailure { e ->
            Log.e(TAG, "Error updating offer", e)
        }
    }
}
