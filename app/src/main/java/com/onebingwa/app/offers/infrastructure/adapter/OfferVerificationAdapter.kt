package com.onebingwa.app.offers.infrastructure.adapter

import com.onebingwa.app.data.local.preferences.EncryptedPreferencesManager
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import com.onebingwa.app.offers.domain.port.outbound.OfferVerificationPort
import com.onebingwa.app.worker.domain.GroupResourceId
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import com.onebingwa.app.worker.domain.currentNamespace
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfferVerificationAdapter @Inject constructor(
    private val encryptedPrefs: EncryptedPreferencesManager,
    private val gson: Gson,
    private val workerCredentials: WorkerCredentialPort,
) : OfferVerificationPort {
    companion object {
        private const val KEY_VERIFICATIONS = "offer_verifications"
    }

    private val _verifications = MutableStateFlow<List<OfferVerificationInfo>>(emptyList())
    override val verifications: Flow<List<OfferVerificationInfo>> =
        _verifications.asStateFlow()

    init {
        loadFromPrefs()
    }

    private fun loadFromPrefs() {
        val json = encryptedPrefs.getString(KEY_VERIFICATIONS) ?: return
        try {
            val parsed = com.google.gson.JsonParser.parseString(json)
            if (parsed.isJsonArray) {
                parsed.asJsonArray.forEach { element ->
                    if (!element.isJsonObject) return@forEach
                    val obj = element.asJsonObject
                    if (!obj.has("namespace")) {
                        val legacy = obj.get("groupId") ?: obj.get("group_id")
                        if (legacy != null) obj.add("namespace", legacy)
                    }
                }
            }
            val type = object : TypeToken<List<OfferVerificationInfo>>() {}.type
            val list: List<OfferVerificationInfo> = gson.fromJson(parsed, type) ?: emptyList()
            _verifications.value = list
        } catch (_: Exception) {
            _verifications.value = emptyList()
        }
    }

    private fun namespaceOf(explicit: String?): String =
        explicit ?: workerCredentials.currentNamespace()

    override suspend fun save(verification: OfferVerificationInfo) {
        val current = _verifications.value.toMutableList()
        val index = current.indexOfFirst {
            it.offerId == verification.offerId && it.namespace == verification.namespace
        }
        if (index >= 0) {
            current[index] = verification
        } else {
            current.add(verification)
        }

        persist(current)
    }

    override suspend fun findByOfferId(offerId: UUID, namespace: String?): OfferVerificationInfo? {
        return findByOfferIdSync(offerId, namespace)
    }

    override fun findByOfferIdSync(offerId: UUID, namespace: String?): OfferVerificationInfo? {
        val scoped = namespaceOf(namespace)
        return _verifications.value.firstOrNull {
            it.offerId == offerId && it.namespace == scoped
        }
    }

    override suspend fun findByCode(code: String, namespace: String?): OfferVerificationInfo? {
        val normalized = code.trim()
        if (normalized.isEmpty()) return null
        val scoped = namespaceOf(namespace)
        return _verifications.value.firstOrNull {
            it.code.equals(normalized, ignoreCase = true) && it.namespace == scoped
        } ?: if (scoped != GroupResourceId.LOCAL) {
            _verifications.value.firstOrNull {
                it.code.equals(normalized, ignoreCase = true) && it.namespace == GroupResourceId.LOCAL
            }
        } else {
            null
        }
    }

    override suspend fun deleteByOfferId(offerId: UUID, namespace: String?) {
        val scoped = namespaceOf(namespace)
        persist(_verifications.value.filterNot {
            it.offerId == offerId && it.namespace == scoped
        })
    }

    override suspend fun deleteByNamespace(namespace: String) {
        if (namespace.isBlank()) return
        persist(_verifications.value.filterNot { it.namespace == namespace })
    }

    override suspend fun clear() {
        persist(emptyList())
    }

    private fun persist(list: List<OfferVerificationInfo>) {
        val json = gson.toJson(list)
        encryptedPrefs.putString(KEY_VERIFICATIONS, json)
        _verifications.value = list
    }
}
