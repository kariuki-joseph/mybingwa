package com.onebingwa.app.successpatterns.infrastructure.adapters.outbound.persistence

import android.util.Log
import com.google.gson.Gson
import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigRepository
import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig
import com.onebingwa.app.successpatterns.infrastructure.mapper.storedSuccessPatternConfigFromJson
import com.onebingwa.app.successpatterns.infrastructure.mapper.toStoredDto
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SuccessPatternStore"
private const val KEY_CONFIG = "ussd_success_patterns_config"
private const val KEY_ETAG = "ussd_success_patterns_etag"

@Singleton
class SecureSuccessPatternStoreAdapter @Inject constructor(
    private val securePrefs: SecurePreferencesManager,
    private val gson: Gson,
) : SuccessPatternConfigRepository {

    override fun get(): SuccessPatternConfig? {
        val json = securePrefs.getString(KEY_CONFIG)?.takeIf { it.isNotBlank() } ?: return null
        return storedSuccessPatternConfigFromJson(gson, json)
    }

    override fun getEtag(): String? =
        securePrefs.getString(KEY_ETAG)?.takeIf { it.isNotBlank() }

    override fun save(config: SuccessPatternConfig, etag: String?) {
        val json = gson.toJson(config.toStoredDto())
        securePrefs.putString(KEY_CONFIG, json)
        if (etag.isNullOrBlank()) {
            securePrefs.remove(KEY_ETAG)
        } else {
            securePrefs.putString(KEY_ETAG, etag)
        }
        Log.i(TAG, "Saved success patterns version=${config.version} count=${config.patterns.size} etag=$etag")
    }

    override fun clear() {
        securePrefs.remove(KEY_CONFIG)
        securePrefs.remove(KEY_ETAG)
    }
}
