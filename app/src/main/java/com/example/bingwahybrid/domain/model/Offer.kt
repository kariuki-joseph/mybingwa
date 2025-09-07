package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.enums.OfferSettingKey
import com.example.bingwahybrid.domain.enums.OfferTag
import com.example.bingwahybrid.domain.enums.OfferType
import org.json.JSONObject
import java.util.UUID

data class Offer(
    val id: UUID,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: OfferType,
    val tag: OfferTag? = null,
    val isSiteLinked: Boolean = false,
    val autoReschedule: Boolean = true,
    val isActive: Boolean = true,
    val settings: Map<OfferSettingKey, String> = emptyMap(),
    val relayDevice: String? = null
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id.toString())
            put("name", name)
            put("ussdCode", ussdCode)
            put("price", price)
            put("type", type.name)
            put("tag", tag?.name ?: JSONObject.NULL)
            put("isSiteLinked", isSiteLinked)
            put("autoReschedule", autoReschedule)
            put("isActive", isActive)
            put("relayDevice", relayDevice ?: JSONObject.NULL)

            // Convert settings map to JSON
            val settingsJson = JSONObject()
            settings.forEach { (key, value) ->
                settingsJson.put(key.name, value)
            }
            put("settings", settingsJson)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): Offer {
            val settings = mutableMapOf<OfferSettingKey, String>()
            if (!json.isNull("settings")) {
                val settingsJson = json.getJSONObject("settings")
                settingsJson.keys().forEach { key ->
                    try {
                        val settingKey = OfferSettingKey.valueOf(key)
                        settings[settingKey] = settingsJson.getString(key)
                    } catch (e: IllegalArgumentException) {
                        // Skip invalid setting keys
                    }
                }
            }

            return Offer(
                id = UUID.fromString(json.getString("id")),
                name = json.getString("name"),
                ussdCode = json.getString("ussdCode"),
                price = json.getInt("price"),
                type = OfferType.valueOf(json.getString("type")),
                tag = if (json.isNull("tag")) null else OfferTag.valueOf(json.getString("tag")),
                isActive = json.getBoolean("isActive"),
                settings = settings
            )
        }
    }
}
