package com.example.bingwahybrid.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Singleton
class EncryptedPreferencesManager @Inject constructor(
    context: Context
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

    fun saveHybridConnectWsUrl(url: String) {
        putString(KEY_HYBRID_CONNECT_WS_URL, url)
    }

    fun getHybridConnectWsUrl(): String? {
        return getString(KEY_HYBRID_CONNECT_WS_URL)
    }

    fun hasHybridConnectWsUrl(): Boolean {
        return contains(KEY_HYBRID_CONNECT_WS_URL) && !getHybridConnectWsUrl().isNullOrBlank()
    }

    fun saveLinkedDevice(device: String) {
        putString(KEY_LINKED_DEVICE, device)
    }

    fun getLinkedDevice(): String? {
        return getString(KEY_LINKED_DEVICE)
    }

    fun hasLinkedDevice(): Boolean {
        return contains(KEY_LINKED_DEVICE) && !getLinkedDevice().isNullOrBlank()
    }

    fun removeLinkedDevice() {
        remove(KEY_LINKED_DEVICE)
    }

    fun removeHybridConnectWsUrl() {
        remove(KEY_HYBRID_CONNECT_WS_URL)
    }

    companion object {
        private const val ENCRYPTED_PREFS_NAME = "encrypted_prefs"
        const val KEY_HYBRID_CONNECT_WS_URL = "hc_ws_url"
        private const val KEY_LINKED_DEVICE = "linked_device"
    }
}

