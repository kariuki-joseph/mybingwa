package com.onebingwa.app.worker.domain

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser

/**
 * Encodes and decodes a set of group memberships.
 * A legacy single-group object (`group_id` / `cluster_id`) loads as a one-element list.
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

    fun fromLegacy(
        credential: String?,
        clusterId: String?,
        groupId: String?,
        clusterName: String?,
        groupName: String?,
        capabilitiesCsv: String?,
    ): List<GroupSubscription> {
        val id = clusterId?.takeIf { it.isNotBlank() }
            ?: groupId?.takeIf { it.isNotBlank() }
            ?: return emptyList()
        val key = credential?.takeIf { it.isNotBlank() } ?: return emptyList()
        return listOf(
            GroupSubscription(
                groupId = id,
                groupName = clusterName?.takeIf { it.isNotBlank() }
                    ?: groupName.orEmpty(),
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
        val groupId = stringOrNull(obj, "groupId", "group_id", "clusterId", "cluster_id")
            ?: return null
        val credential = stringOrNull(obj, "credential", "device_key", "deviceKey")
            ?: return null
        return GroupSubscription(
            groupId = groupId,
            groupName = stringOrNull(obj, "groupName", "group_name", "clusterName", "cluster_name")
                .orEmpty(),
            description = stringOrNull(obj, "description").orEmpty(),
            credential = credential,
            capabilities = stringList(obj, "capabilities"),
            offerIds = stringList(obj, "offerIds", "offer_ids").toSet(),
            lastSyncCursor = stringOrNull(obj, "lastSyncCursor", "last_sync_cursor"),
            lastSyncedAt = obj.get("lastSyncedAt")?.takeIf { it.isJsonPrimitive }?.asLong
                ?: obj.get("last_synced_at")?.takeIf { it.isJsonPrimitive }?.asLong,
        )
    }

    private fun toJson(membership: GroupSubscription): JsonObject {
        val obj = JsonObject()
        obj.addProperty("groupId", membership.groupId)
        obj.addProperty("groupName", membership.groupName)
        if (membership.description.isNotBlank()) {
            obj.addProperty("description", membership.description)
        }
        obj.addProperty("credential", membership.credential)
        obj.add("capabilities", JsonArray().also { array ->
            membership.capabilities.forEach { array.add(it) }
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
}
