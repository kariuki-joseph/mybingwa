package com.onebingwa.app.offers.domain.model

import com.onebingwa.app.offers.domain.enums.OfferTag
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.sms.domain.utils.CompletionMessageMatcher
import org.json.JSONObject
import java.util.UUID

data class Offer(
    val id: UUID,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: OfferType,
    val tag: OfferTag? = null,
    val autoReschedule: Boolean = false,
    val autoRescheduleRunTime: String = "00:01",
    val isActive: Boolean = true,
    val isVerified: Boolean = false,
    val isDirty: Boolean = true,
    val autoRetryConnectionProblems: Boolean = true,
    val autoRetry: Boolean = true,
    val numberOfRetries: Int = 2,
    val retryIntervalMins: Int = 1,
    val ussdTimeoutMillis: Long = 40_000L,
    val relayDevice: String? = null,
    val strictMode: Boolean = false,
    val completionMessage: String? = null,
    val namespace: String = "",
) {
    fun canEnableStrictMode(): Boolean =
        !completionMessage.isNullOrBlank() &&
            CompletionMessageMatcher.hasPhonePlaceholder(completionMessage)

    fun strictModeIfAllowed(wantsStrictMode: Boolean): Boolean =
        wantsStrictMode && canEnableStrictMode()

    fun awaitingCompletionMessage(): Boolean =
        strictMode && (canEnableStrictMode() || isBingwaOffer())

        
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id.toString())
            put("name", name)
            put("ussdCode", ussdCode)
            put("price", price)
            put("type", type.name)
            put("tag", tag?.name ?: JSONObject.NULL)
            put("autoReschedule", autoReschedule)
            put("autoSchedulesRunTime", autoRescheduleRunTime)
            put("autoRetryConnectionProblems", autoRetryConnectionProblems)
            put("autoRetry", autoRetry)
            put("numberOfRetries", numberOfRetries)
            put("retryIntervalMins", retryIntervalMins)
            put("ussdTimeoutMillis", ussdTimeoutMillis)
            put("isActive", isActive)
            put("relayDevice", relayDevice ?: JSONObject.NULL)
            put("strictMode", strictMode)
            put("completionMessage", completionMessage ?: JSONObject.NULL)
            put("namespace", namespace)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): Offer {
            return Offer(
                id = UUID.fromString(json.getString("id")),
                name = json.getString("name"),
                ussdCode = json.getString("ussdCode"),
                price = json.getInt("price"),
                type = OfferType.valueOf(json.getString("type")),
                tag = if (json.isNull("tag")) null else OfferTag.valueOf(json.getString("tag")),
                autoReschedule = json.optBoolean("autoReschedule", false),
                autoRescheduleRunTime = json.optString("autoSchedulesRunTime", "00:01"),
                autoRetryConnectionProblems = json.optBoolean("autoRetryConnectionProblems", false),
                autoRetry = json.optBoolean("autoRetry", false),
                numberOfRetries = json.optInt("numberOfRetries", 0),
                retryIntervalMins = json.optInt("retryIntervalMins", 1),
                ussdTimeoutMillis = json.optLong("ussdTimeoutMillis", 40_000L),
                isActive = json.optBoolean("isActive", false),
                relayDevice = if (json.isNull("relayDevice")) null else json.getString("relayDevice"),
                strictMode = json.optBoolean("strictMode", false),
                completionMessage = if (json.isNull("completionMessage")) {
                    null
                } else {
                    json.getString("completionMessage").takeIf { it.isNotBlank() }
                },
                namespace = json.optString("namespace", json.optString("groupId", "")),
            )
        }
    }
}

fun Offer.isBingwaOffer(): Boolean {
    val parts = ussdCode
        .trim()
        .replace("[", "")
        .replace("]", "")
        .removePrefix("*")
        .removeSuffix("#")
        .split("*")

    return parts.zipWithNext().any { (a, b) -> a == "180" && b == "5" }
}