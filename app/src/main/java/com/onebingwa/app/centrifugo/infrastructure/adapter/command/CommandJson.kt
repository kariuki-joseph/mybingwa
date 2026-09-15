package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

/**
 * Centrifugo publication `data` fields are always snake_case.
 */
object CommandDataKeys {
    const val USSD_CODE = "ussd"
    const val SIM_SLOT = "sim_slot"
    const val OFFER_CODE = "offer_code"
    const val OFFER_ID = "offer_id"
    const val NAMESPACE = "namespace"
    const val CLUSTER_ID = "cluster_id"
    const val PHONE_NUMBERS = "phone_numbers"
    const val PHONE = "phone"
    const val AMOUNT = "amount"
    const val TRANSFER_ID = "transfer_id"
    const val COMMAND_ID = "command_id"
    const val MESSAGE = "message"
    const val VERSION = "version"
    const val DISPLAY_NAME = "display_name"
}

fun JsonObject?.stringOrNull(key: String): String? {
    if (this == null) return null
    return get(key)
        ?.takeIf { !it.isJsonNull && it.isJsonPrimitive }
        ?.asString
        ?.trim()
        ?.takeIf { it.isNotBlank() }
}

/**
 * App-level partition key for offers/transactions.
 * Wire payloads use backend `cluster_id`; map that to [namespace] here.
 * Optional `namespace` remains accepted for older/local payloads.
 */
fun JsonObject?.commandNamespaceOrNull(): String? =
    stringOrNull(CommandDataKeys.CLUSTER_ID) ?: stringOrNull(CommandDataKeys.NAMESPACE)

fun JsonObject?.intOrNull(key: String): Int? {
    if (this == null) return null
    val element = get(key)?.takeIf { !it.isJsonNull && it.isJsonPrimitive } ?: return null
    val primitive = element.asJsonPrimitive
    return when {
        primitive.isNumber -> primitive.asInt
        primitive.isString -> primitive.asString.trim().toIntOrNull()
        else -> null
    }
}

fun JsonObject?.stringListOrEmpty(key: String): List<String> {
    if (this == null) return emptyList()
    return parseStringList(get(key))
}

private fun parseStringList(element: JsonElement?): List<String> {
    if (element == null || element.isJsonNull) return emptyList()
    return when {
        element.isJsonArray -> {
            val array: JsonArray = element.asJsonArray
            array.mapNotNull { item ->
                item?.takeIf { !it.isJsonNull && it.isJsonPrimitive }
                    ?.asString
                    ?.trim()
                    ?.takeIf { it.isNotBlank() }
            }
        }

        element.isJsonPrimitive -> {
            element.asString.trim().takeIf { it.isNotBlank() }?.let { listOf(it) }.orEmpty()
        }

        else -> emptyList()
    }
}
