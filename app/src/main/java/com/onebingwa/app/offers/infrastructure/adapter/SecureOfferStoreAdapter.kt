package com.onebingwa.app.offers.infrastructure.adapter

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.infrastructure.dto.StoredOfferDto
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.offers.infrastructure.mapper.toStoredDto
import com.onebingwa.app.offers.application.ports.outbound.OfferStorePort
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.domain.currentNamespace
import com.onebingwa.app.worker.infrastructure.dto.toWorkerProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Secure-prefs offer store partitioned by [Offer.namespace].
 * Storage shape: `Map<namespace, List<StoredOfferDto>>`.
 */
@Singleton
class SecureOfferStoreAdapter @Inject constructor(
    private val securePrefs: SecurePreferencesManager,
    private val gson: Gson,
    private val apiService: ApiService,
    private val workerCredentials: WorkerCredentialPort,
) : OfferStorePort {

    private val offersByNamespace =
        ConcurrentHashMap<String, List<Offer>>(loadFromPrefs())

    private val snapshot = MutableStateFlow(snapshotMap())

    @OptIn(ExperimentalCoroutinesApi::class)
    override val offers: Flow<List<Offer>> =
        workerCredentials.observeMemberships()
            .map { workerCredentials.currentNamespace() }
            .distinctUntilChanged()
            .flatMapLatest { namespace ->
                snapshot.map { it[namespace].orEmpty() }
            }

    init {
        // Drop retired verification cache if present.
        securePrefs.remove(LEGACY_KEY_VERIFICATIONS)
    }

    private fun namespaceOf(explicit: String?): String =
        explicit?.takeIf { it.isNotBlank() } ?: workerCredentials.currentNamespace()

    override suspend fun addOffer(offer: Offer) {
        upsert(offer)
    }

    override suspend fun getOfferById(id: UUID, namespace: String?): Offer? {
        val scoped = if (!namespace.isNullOrBlank()) namespace.trim() else namespaceOf(null)
        return offersByNamespace[scoped]?.firstOrNull { it.id == id }
    }

    override suspend fun getOffer(namespace: String, id: UUID): Offer? =
        offersByNamespace[namespace]?.firstOrNull { it.id == id }

    override fun getOfferSync(namespace: String, id: UUID): Offer? =
        offersByNamespace[namespace]?.firstOrNull { it.id == id }

    override suspend fun getAllOffers(namespace: String?): List<Offer> =
        offersByNamespace[namespaceOf(namespace)].orEmpty()

    override suspend fun findByCode(code: String, namespace: String?): Offer? =
        findByCodeSync(code, namespace)

    override fun findByCodeSync(code: String, namespace: String?): Offer? {
        val normalized = code.trim()
        if (normalized.isEmpty()) return null
        val scoped = if (!namespace.isNullOrBlank()) namespace.trim() else namespaceOf(null)
        return offersByNamespace[scoped]?.firstOrNull {
            it.code.equals(normalized, ignoreCase = true)
        }
    }

    override suspend fun updateOffer(updatedOffer: Offer): Offer {
        upsert(updatedOffer)
        return getOffer(updatedOffer.namespace, updatedOffer.id) ?: updatedOffer
    }

    override suspend fun deleteOffer(offer: Offer) {
        deleteOffer(offer.namespace, offer.id)
    }

    override suspend fun deleteOfferById(offerId: UUID, namespace: String?) {
        deleteOffer(namespaceOf(namespace), offerId)
    }

    override suspend fun deleteOffer(namespace: String, offerId: UUID) {
        val current = offersByNamespace[namespace] ?: return
        val next = current.filterNot { it.id == offerId }
        if (next.size == current.size) return
        if (next.isEmpty()) {
            offersByNamespace.remove(namespace)
        } else {
            offersByNamespace[namespace] = next
        }
        persist()
    }

    override suspend fun replaceOffers(namespace: String, offers: List<Offer>) {
        val scoped = namespace.trim()
        if (scoped.isEmpty()) return
        if (offers.isEmpty()) {
            offersByNamespace.remove(scoped)
        } else {
            offersByNamespace[scoped] = offers.map { offer ->
                if (offer.namespace == scoped) offer else offer.copy(namespace = scoped)
            }
        }
        persist()
    }

    override suspend fun deleteOffersByNamespace(namespace: String) {
        if (offersByNamespace.remove(namespace) != null) {
            persist()
        }
    }

    override suspend fun clearLocalOffers() {
        deleteOffersByNamespace(workerCredentials.currentNamespace())
    }

    override suspend fun clearAllOffers() {
        if (offersByNamespace.isEmpty()) return
        offersByNamespace.clear()
        persist()
    }

    override suspend fun getOffersByNamespace(namespace: String?): List<Offer> {
        val scoped = namespace?.takeIf { it.isNotBlank() } ?: workerCredentials.currentNamespace()

        val profileResponse = apiService.getWorkerProfile(scoped)
        if (!profileResponse.isSuccessful) {
            val message = profileResponse.errorBody()?.toApiError()?.message
                ?: "Error fetching worker profile"
            throw Exception(message)
        }
        val offersHref =
            profileResponse.body()?.data?.toWorkerProfile()?.groups
                ?.firstOrNull { it.namespace == scoped }
                ?.offersHref
                ?.takeIf { it.isNotBlank() }
                ?: return emptyList()

        val response = apiService.getClusterOffers(offersHref, scoped)
        if (!response.isSuccessful) {
            val message =
                response.errorBody()?.toApiError()?.message ?: "Error fetching worker offers"
            throw Exception(message)
        }
        return response.body()?.data?.offers.orEmpty().map { it.toDomain(scoped) }
    }

    private fun upsert(offer: Offer) {
        val namespace = offer.namespace
        val current = offersByNamespace[namespace].orEmpty().toMutableList()
        val index = current.indexOfFirst { it.id == offer.id }
        if (index >= 0) {
            current[index] = offer
        } else {
            current.add(offer)
        }
        offersByNamespace[namespace] = current
        persist()
    }

    private fun persist() {
        val stored: Map<String, List<StoredOfferDto>> = offersByNamespace.mapValues { (_, offers) ->
            offers.map { it.toStoredDto() }
        }
        securePrefs.putString(KEY_OFFERS, gson.toJson(stored))
        snapshot.value = snapshotMap()
    }

    private fun snapshotMap(): Map<String, List<Offer>> =
        offersByNamespace.mapValues { it.value.toList() }

    private fun loadFromPrefs(): Map<String, List<Offer>> {
        val json = securePrefs.getString(KEY_OFFERS)?.takeIf { it.isNotBlank() }
            ?: return emptyMap()
        return try {
            val type = object : TypeToken<Map<String, List<StoredOfferDto>>>() {}.type
            val raw: Map<String, List<StoredOfferDto>> = gson.fromJson(json, type) ?: emptyMap()
            raw.mapValues { (_, list) -> list.mapNotNull { it.toDomain() } }
                .filterValues { it.isNotEmpty() }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    companion object {
        private const val KEY_OFFERS = "secure_offers_by_namespace"
        private const val LEGACY_KEY_VERIFICATIONS = "offer_verifications"
    }
}
