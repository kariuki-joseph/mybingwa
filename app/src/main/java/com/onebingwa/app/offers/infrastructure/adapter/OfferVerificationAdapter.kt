package com.onebingwa.app.offers.infrastructure.adapter

import com.onebingwa.app.data.local.preferences.EncryptedPreferencesManager
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import com.onebingwa.app.offers.domain.port.outbound.OfferVerificationPort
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
    private val gson: Gson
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
            val type = object : TypeToken<List<OfferVerificationInfo>>() {}.type
            val list: List<OfferVerificationInfo> = gson.fromJson(json, type) ?: emptyList()
            _verifications.value = list
        } catch (_: Exception) {
            _verifications.value = emptyList()
        }
    }

    override suspend fun save(verification: OfferVerificationInfo) {
        val current = _verifications.value.toMutableList()
        val index = current.indexOfFirst { it.offerId == verification.offerId }
        if (index >= 0) {
            current[index] = verification
        } else {
            current.add(verification)
        }

        persist(current)
    }

    override suspend fun findByOfferId(offerId: UUID): OfferVerificationInfo? {
        return findByOfferIdSync(offerId)
    }

    override fun findByOfferIdSync(offerId: UUID): OfferVerificationInfo? {
        return _verifications.value.firstOrNull { it.offerId == offerId }
    }

    override suspend fun findByCode(code: String): OfferVerificationInfo? {
        val normalized = code.trim()
        if (normalized.isEmpty()) return null
        return _verifications.value.firstOrNull { it.code.equals(normalized, ignoreCase = true) }
    }

    override suspend fun deleteByOfferId(offerId: UUID) {
        val updated = _verifications.value.filterNot { it.offerId == offerId }
        persist(updated)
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