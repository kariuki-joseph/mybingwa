package com.onebingwa.app.offers.domain.model

import com.onebingwa.app.offers.domain.enums.OfferTag
import com.onebingwa.app.offers.domain.enums.OfferType
import org.json.JSONObject
import java.util.UUID

class Offer private constructor(
    val id: UUID,
    val name: String,
    val ussdCode: String,
    val price: Int,
    val type: OfferType,
    val tag: OfferTag? = null,
    val autoReschedule: Boolean = false,
    val autoRescheduleRunTime: String = "00:01",
    val autoRetryConnectionProblems: Boolean = true,
    val autoRetry: Boolean = true,
    val numberOfRetries: Int = 2,
    val retryIntervalMins: Int = 1,
    val ussdTimeoutMillis: Long = 40_000L,
    val strictMode: Boolean = false,
    val completionMessage: String? = null,
    val namespace: String = "",
) {
    fun isBingwaOffer(): Boolean {
        val parts = ussdCode
            .trim()
            .replace("[", "")
            .replace("]", "")
            .removePrefix("*")
            .removeSuffix("#")
            .split("*")

        return parts.zipWithNext().any { (a, b) -> a == "180" && b == "5" }
    }

    fun canEnableStrictMode(): Boolean =
        !completionMessage.isNullOrBlank() &&
            completionMessage.contains(PHONE_PLACEHOLDER)

    fun awaitingCompletionMessage(): Boolean =
        strictMode && (canEnableStrictMode() || isBingwaOffer())

    fun copy(
        id: UUID = this.id,
        name: String = this.name,
        ussdCode: String = this.ussdCode,
        price: Int = this.price,
        type: OfferType = this.type,
        tag: OfferTag? = this.tag,
        autoReschedule: Boolean = this.autoReschedule,
        autoRescheduleRunTime: String = this.autoRescheduleRunTime,
        autoRetryConnectionProblems: Boolean = this.autoRetryConnectionProblems,
        autoRetry: Boolean = this.autoRetry,
        numberOfRetries: Int = this.numberOfRetries,
        retryIntervalMins: Int = this.retryIntervalMins,
        ussdTimeoutMillis: Long = this.ussdTimeoutMillis,
        strictMode: Boolean = this.strictMode,
        completionMessage: String? = this.completionMessage,
        namespace: String = this.namespace,
    ): Offer = Offer(
        id = id,
        name = name,
        ussdCode = ussdCode,
        price = price,
        type = type,
        tag = tag,
        autoReschedule = autoReschedule,
        autoRescheduleRunTime = autoRescheduleRunTime,
        autoRetryConnectionProblems = autoRetryConnectionProblems,
        autoRetry = autoRetry,
        numberOfRetries = numberOfRetries,
        retryIntervalMins = retryIntervalMins,
        ussdTimeoutMillis = ussdTimeoutMillis,
        strictMode = strictMode,
        completionMessage = completionMessage,
        namespace = namespace,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Offer) return false
        return id == other.id &&
            name == other.name &&
            ussdCode == other.ussdCode &&
            price == other.price &&
            type == other.type &&
            tag == other.tag &&
            autoReschedule == other.autoReschedule &&
            autoRescheduleRunTime == other.autoRescheduleRunTime &&
            autoRetryConnectionProblems == other.autoRetryConnectionProblems &&
            autoRetry == other.autoRetry &&
            numberOfRetries == other.numberOfRetries &&
            retryIntervalMins == other.retryIntervalMins &&
            ussdTimeoutMillis == other.ussdTimeoutMillis &&
            strictMode == other.strictMode &&
            completionMessage == other.completionMessage &&
            namespace == other.namespace
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + ussdCode.hashCode()
        result = 31 * result + price
        result = 31 * result + type.hashCode()
        result = 31 * result + (tag?.hashCode() ?: 0)
        result = 31 * result + autoReschedule.hashCode()
        result = 31 * result + autoRescheduleRunTime.hashCode()
        result = 31 * result + autoRetryConnectionProblems.hashCode()
        result = 31 * result + autoRetry.hashCode()
        result = 31 * result + numberOfRetries
        result = 31 * result + retryIntervalMins
        result = 31 * result + ussdTimeoutMillis.hashCode()
        result = 31 * result + strictMode.hashCode()
        result = 31 * result + (completionMessage?.hashCode() ?: 0)
        result = 31 * result + namespace.hashCode()
        return result
    }

    companion object {
        const val PHONE_PLACEHOLDER = "@phone"

        fun create(
            id: UUID,
            name: String,
            ussdCode: String,
            price: Int,
            type: OfferType,
            tag: OfferTag? = null,
            autoReschedule: Boolean = false,
            autoRescheduleRunTime: String = "00:01",
            autoRetryConnectionProblems: Boolean = true,
            autoRetry: Boolean = true,
            numberOfRetries: Int = 2,
            retryIntervalMins: Int = 1,
            ussdTimeoutMillis: Long = 40_000L,
            strictMode: Boolean = false,
            completionMessage: String? = null,
            namespace: String = "",
        ): Offer {
            val trimmedName = name.trim()
            val trimmedUssd = ussdCode.trim()
            require(trimmedName.isNotEmpty()) { "Offer requires a name" }
            require(trimmedUssd.isNotEmpty()) { "Offer requires a ussdCode" }
            require(price >= 0) { "Offer price must be non-negative" }
            require(numberOfRetries >= 0) { "Offer numberOfRetries must be non-negative" }
            require(retryIntervalMins >= 0) { "Offer retryIntervalMins must be non-negative" }
            require(ussdTimeoutMillis > 0L) { "Offer ussdTimeoutMillis must be positive" }
            val normalizedCompletion = completionMessage?.trim()?.takeIf { it.isNotEmpty() }
            if (strictMode) {
                require(
                    !normalizedCompletion.isNullOrBlank() &&
                        normalizedCompletion.contains(PHONE_PLACEHOLDER),
                ) {
                    "Strict mode requires a completion message with $PHONE_PLACEHOLDER"
                }
            }
            return Offer(
                id = id,
                name = trimmedName,
                ussdCode = trimmedUssd,
                price = price,
                type = type,
                tag = tag,
                autoReschedule = autoReschedule,
                autoRescheduleRunTime = autoRescheduleRunTime.trim().ifBlank { "00:01" },
                autoRetryConnectionProblems = autoRetryConnectionProblems,
                autoRetry = autoRetry,
                numberOfRetries = numberOfRetries,
                retryIntervalMins = retryIntervalMins,
                ussdTimeoutMillis = ussdTimeoutMillis,
                strictMode = strictMode,
                completionMessage = normalizedCompletion,
                namespace = namespace.trim(),
            )
        }

        fun reconstitute(
            id: UUID,
            name: String,
            ussdCode: String,
            price: Int,
            type: OfferType,
            tag: OfferTag? = null,
            autoReschedule: Boolean = false,
            autoRescheduleRunTime: String = "00:01",
            autoRetryConnectionProblems: Boolean = true,
            autoRetry: Boolean = true,
            numberOfRetries: Int = 2,
            retryIntervalMins: Int = 1,
            ussdTimeoutMillis: Long = 40_000L,
            strictMode: Boolean = false,
            completionMessage: String? = null,
            namespace: String = "",
        ): Offer = Offer(
            id = id,
            name = name,
            ussdCode = ussdCode,
            price = price,
            type = type,
            tag = tag,
            autoReschedule = autoReschedule,
            autoRescheduleRunTime = autoRescheduleRunTime,
            autoRetryConnectionProblems = autoRetryConnectionProblems,
            autoRetry = autoRetry,
            numberOfRetries = numberOfRetries,
            retryIntervalMins = retryIntervalMins,
            ussdTimeoutMillis = ussdTimeoutMillis,
            strictMode = strictMode,
            completionMessage = completionMessage,
            namespace = namespace,
        )

        fun fromJson(json: JSONObject): Offer {
            return reconstitute(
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
                completionMessage = if (json.isNull("completionMessage")) {
                    null
                } else {
                    json.getString("completionMessage").takeIf { it.isNotBlank() }
                },
                namespace = json.optString("namespace", ""),
            )
        }
    }
}
