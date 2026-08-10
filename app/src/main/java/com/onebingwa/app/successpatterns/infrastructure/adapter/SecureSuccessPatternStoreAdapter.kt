package com.onebingwa.app.successpatterns.infrastructure.adapter

import android.util.Log
import com.google.gson.Gson
import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig
import com.onebingwa.app.successpatterns.domain.port.outbound.SuccessPatternStorePort
import com.onebingwa.app.successpatterns.infrastructure.dto.SuccessPatternConfigDto
import com.onebingwa.app.successpatterns.infrastructure.mapper.toDomain
import com.onebingwa.app.successpatterns.infrastructure.mapper.toDto
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SuccessPatternStore"
private const val KEY_CONFIG = "ussd_success_patterns_config_v2"

@Singleton
class SecureSuccessPatternStoreAdapter @Inject constructor(
    private val securePrefs: SecurePreferencesManager,
    private val gson: Gson,
) : SuccessPatternStorePort {

    override fun get(): SuccessPatternConfig? {
        val json = securePrefs.getString(KEY_CONFIG)?.takeIf { it.isNotBlank() } ?: return null
        return try {
            gson.fromJson(json, SuccessPatternConfigDto::class.java)?.toDomain()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse stored success patterns", e)
            null
        }
    }

    override fun save(config: SuccessPatternConfig) {
        val json = gson.toJson(config.toDto())
        securePrefs.putString(KEY_CONFIG, json)
        Log.i(TAG, "Saved success patterns version=${config.version} count=${config.patterns.size}")
    }

    override fun clear() {
        securePrefs.remove(KEY_CONFIG)
    }
}
