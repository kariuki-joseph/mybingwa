package com.example.bingwahybrid.data.subscriptions.repository

import com.example.bingwahybrid.domain.subscriptions.model.SignedSubscription
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubscriptionJsonSerializer @Inject constructor() {
    private val gson = Gson()
    private val subscriptionsType = object : TypeToken<Map<String, SignedSubscription>>() {}.type

    fun serialize(subscriptions: Map<String, SignedSubscription>): String {
        return gson.toJson(subscriptions)
    }

    fun deserialize(json: String?): Map<String, SignedSubscription> {
        if (json.isNullOrBlank()) {
            return emptyMap()
        }

        return try {
            gson.fromJson(json, subscriptionsType) ?: emptyMap()
        } catch (e: JsonSyntaxException) {
            throw Exception("Failed to deserialize subscriptions: Invalid JSON format", e)
        } catch (e: Exception) {
            throw Exception("Failed to deserialize subscriptions: ${e.message}", e)
        }
    }
}

