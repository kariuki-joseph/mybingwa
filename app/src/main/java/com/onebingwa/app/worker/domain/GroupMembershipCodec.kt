package com.onebingwa.app.worker.domain

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser

/**
 * Encodes and decodes a set of group memberships keyed by [GroupSubscription.namespace].
 */
object GroupMembershipCodec {
    fun encode(memberships: List<GroupSubscription>): String {
        val array = JsonArray()
        memberships.forEach { array.add(toJson(it)) }
        return array.toString()
    }

    fun decode(json: String?): List<GroupSubscription> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val element = JsonParser.parseString(json)
            decodeElement(element)
        }.getOrDefault(emptyList())
    }

    /**
     * One-time bootstrap from pre-memberships secure prefs keys.
     * Prefer [KEY_MEMBERSHIPS] JSON going forward.
     */
    fun fromLegacyPrefs(
        credential: String?,
        namespace: String?,
        clusterName: String?,
        capabilitiesCsv: String?,
    ): List<GroupSubscription> {
        val id = namespace?.takeIf { it.isNotBlank() } ?: return emptyList()
        val key = credential?.takeIf { it.isNotBlank() } ?: return emptyList()
        return listOf(
            GroupSubscription.reconstitute(
                namespace = id,
                groupName = clusterName.orEmpty(),
                credential = key,
                capabilities = parseCapabilities(capabilitiesCsv),
            ),
        )
    }

    private fun decodeElement(element: JsonElement): List<GroupSubscription> {
        if (element.isJsonArray) {
            return element.asJsonArray.mapNotNull { parseObject(it) }
        }
        if (!element.isJsonObject) return emptyList()
        val obj = element.asJsonObject
        val nested = obj.get("memberships") ?: obj.get("groups")
        if (nested != null && nested.isJsonArray) {
            return nested.asJsonArray.mapNotNull { parseObject(it) }
        }
        return listOfNotNull(parseObject(obj))
    }

    private fun parseObject(element: JsonElement): GroupSubscription? {
        if (!element.isJsonObject) return null
        val obj = element.asJsonObject
        // Local memberships JSON may still use pre-rename keys; map once at this boundary.
        val namespace = stringOrNull(obj, "namespace", "groupId", "group_id", "clusterId", "cluster_id")
            ?: return null
        val credential = stringOrNull(obj, "credential", "device_key", "deviceKey")
            ?: return null
        val kind = when (stringOrNull(obj, "kind")?.lowercase()) {
            "connect" -> MembershipKind.CONNECT
            else -> if (namespace == CONNECT_NAMESPACE) MembershipKind.CONNECT else MembershipKind.WORKER
        }
        return GroupSubscription.reconstitute(
            namespace = namespace,
            groupName = stringOrNull(obj, "groupName", "group_name", "clusterName", "cluster_name")
                .orEmpty(),
            description = stringOrNull(obj, "description").orEmpty(),
            credential = credential,
            capabilities = stringList(obj, "capabilities"),
            offerIds = stringList(obj, "offerIds", "offer_ids").toSet(),
            lastSyncCursor = stringOrNull(obj, "lastSyncCursor", "last_sync_cursor"),
            lastSyncedAt = obj.get("lastSyncedAt")?.takeIf { it.isJsonPrimitive }?.asLong
                ?: obj.get("last_synced_at")?.takeIf { it.isJsonPrimitive }?.asLong,
            kind = kind,
            webhookUrl = stringOrNull(obj, "webhookUrl", "webhook_url").orEmpty(),
            routingAmounts = intList(obj, "routingAmounts", "routing_amounts"),
            offerSellPrices = sellPrices(obj),
        )
    }

    private fun toJson(membership: GroupSubscription): JsonObject {
        val obj = JsonObject()
        obj.addProperty("namespace", membership.namespace)
        obj.addProperty("groupName", membership.groupName)
        obj.addProperty("kind", membership.kind.name.lowercase())
        if (membership.description.isNotBlank()) {
            obj.addProperty("description", membership.description)
        }
        if (membership.webhookUrl.isNotBlank()) {
            obj.addProperty("webhookUrl", membership.webhookUrl)
        }
        obj.addProperty("credential", membership.credential)
        obj.add("capabilities", JsonArray().also { array ->
            membership.serializedCapabilities().forEach { array.add(it) }
        })
        obj.add("offerIds", JsonArray().also { array ->
            membership.offerIds.forEach { array.add(it) }
        })
        membership.lastSyncCursor?.let { obj.addProperty("lastSyncCursor", it) }
        membership.lastSyncedAt?.let { obj.addProperty("lastSyncedAt", it) }
        return obj
    }

    private fun stringOrNull(obj: JsonObject, vararg keys: String): String? {
        for (key in keys) {
            val value = obj.get(key)
                ?.takeIf { it.isJsonPrimitive && !it.isJsonNull }
                ?.asString
                ?.trim()
            if (!value.isNullOrBlank()) return value
        }
        return null
    }

    private fun stringList(obj: JsonObject, vararg keys: String): List<String> {
        for (key in keys) {
            val element = obj.get(key) ?: continue
            if (element.isJsonArray) {
                return element.asJsonArray.mapNotNull {
                    it.takeIf { item -> item.isJsonPrimitive }?.asString?.trim()?.takeIf { value -> value.isNotBlank() }
                }
            }
            if (element.isJsonPrimitive) {
                return parseCapabilities(element.asString)
            }
        }
        return emptyList()
    }

    private fun parseCapabilities(raw: String?): List<String> =
        raw?.split(',')
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            .orEmpty()

    private fun intList(obj: JsonObject, vararg keys: String): List<Int> {
        for (key in keys) {
            val element = obj.get(key) ?: continue
            if (element.isJsonArray) {
                return element.asJsonArray.mapNotNull {
                    it.takeIf { item -> item.isJsonPrimitive }?.asInt
                }
            }
        }
        return emptyList()
    }

    private fun sellPrices(obj: JsonObject): List<OfferSellPrice> {
        val element = obj.get("offerSellPrices") ?: obj.get("offer_sell_prices") ?: return emptyList()
        if (!element.isJsonArray) return emptyList()
        return element.asJsonArray.mapNotNull { item ->
            if (!item.isJsonObject) return@mapNotNull null
            val row = item.asJsonObject
            val offerId = stringOrNull(row, "offerId", "offer_id") ?: return@mapNotNull null
            OfferSellPrice(
                clusterId = stringOrNull(row, "clusterId", "cluster_id", "namespace").orEmpty(),
                offerId = offerId,
                sellAmounts = intList(row, "sellAmounts", "sell_amounts"),
            )
        }
    }
}
