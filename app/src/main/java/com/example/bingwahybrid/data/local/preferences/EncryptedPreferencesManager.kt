package com.example.bingwahybrid.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Singleton
class EncryptedPreferencesManager @Inject constructor(
    context: Context,
    private val gson: Gson
) {
    private val masterKey: MasterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val encryptedSharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        ENCRYPTED_PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun putString(key: String, value: String) {
        encryptedSharedPreferences.edit { putString(key, value) }
    }

    fun getString(key: String, defaultValue: String? = null): String? {
        return encryptedSharedPreferences.getString(key, defaultValue)
    }

    fun remove(key: String) {
        encryptedSharedPreferences.edit { remove(key) }
    }

    fun clear() {
        encryptedSharedPreferences.edit { clear() }
    }

    fun contains(key: String): Boolean {
        return encryptedSharedPreferences.contains(key)
    }

    fun getHybridConnectWsUrl(): String? {
        return getString(KEY_HYBRID_CONNECT_WS_URL)
    }

    fun saveDeviceConnection(serverId: String, deviceModel: String) {
        val connections = getDeviceConnections().toMutableMap()
        connections[serverId] = deviceModel
        putString(KEY_DEVICE_CONNECTIONS, gson.toJson(connections))
    }

    fun getDeviceConnections(): Map<String, String> {
        val json = getString(KEY_DEVICE_CONNECTIONS) ?: return emptyMap()
        return try {
            gson.fromJson(json, Map::class.java) as? Map<String, String> ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun getAllServerIds(): Set<String> {
        return getDeviceConnections().keys
    }

    fun removeDeviceConnection(serverId: String) {
        val connections = getDeviceConnections().toMutableMap()
        connections.remove(serverId)
        if (connections.isEmpty()) {
            remove(KEY_DEVICE_CONNECTIONS)
        } else {
            putString(KEY_DEVICE_CONNECTIONS, gson.toJson(connections))
        }
    }

    fun hasAnyLinkedDevice(): Boolean {
        return getDeviceConnections().isNotEmpty()
    }
    
    // Store serverId -> URL mapping for connection management
    fun saveServerUrl(serverId: String, url: String) {
        val serverUrls = getServerUrls().toMutableMap()
        serverUrls[serverId] = url
        putString(KEY_SERVER_URLS, gson.toJson(serverUrls))
    }
    
    fun getServerUrls(): Map<String, String> {
        val json = getString(KEY_SERVER_URLS) ?: return emptyMap()
        return try {
            gson.fromJson(json, Map::class.java) as? Map<String, String> ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }
    
    fun getUrlForServerId(serverId: String): String? {
        return getServerUrls()[serverId]
    }
    
    fun removeServerUrl(serverId: String) {
        val serverUrls = getServerUrls().toMutableMap()
        serverUrls.remove(serverId)
        if (serverUrls.isEmpty()) {
            remove(KEY_SERVER_URLS)
        } else {
            putString(KEY_SERVER_URLS, gson.toJson(serverUrls))
        }
    }

    companion object {
        private const val ENCRYPTED_PREFS_NAME = "encrypted_prefs"
        const val KEY_HYBRID_CONNECT_WS_URL = "hc_ws_url"
        private const val KEY_DEVICE_CONNECTIONS = "device_connections"
        private const val KEY_SERVER_URLS = "server_urls"
    }
}