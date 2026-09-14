package com.onebingwa.app.offers.infrastructure.adapter

import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.offers.infrastructure.mapper.toEntity
import com.onebingwa.app.offers.infrastructure.mapper.toLocalOffer
import com.onebingwa.app.offers.infrastructure.mapper.toVerifiedPair
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import com.onebingwa.app.offers.infrastructure.dao.OfferDao
import com.onebingwa.app.offers.infrastructure.dao.OfferSettingDao
import com.onebingwa.app.offers.infrastructure.dao.OfferTransitionRuleDao
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.ports.outbound.OfferStorePort
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.domain.currentNamespace
import com.onebingwa.app.worker.infrastructure.dto.toWorkerProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomOfferStoreAdapter @Inject constructor(
    private val offerDao: OfferDao,
    private val offerSettingDao: OfferSettingDao,
    private val offerTransitionRuleDao: OfferTransitionRuleDao,
    private val apiService: ApiService,
    private val workerCredentials: WorkerCredentialPort,
) : OfferStorePort {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val offers: Flow<List<Offer>> =
        workerCredentials.observeMemberships()
            .map { workerCredentials.currentNamespace() }
            .distinctUntilChanged()
            .flatMapLatest { namespace ->
                offerDao.getOffersFlow(namespace).map { entities ->
                    entities.map { it.toDomain() }
                }
            }

    private fun namespaceOf(explicit: String?): String =
        explicit?.takeIf { it.isNotBlank() } ?: workerCredentials.currentNamespace()

    override suspend fun addOffer(offer: Offer) {
        offerDao.insert(offer.toEntity())
    }

    override suspend fun getOfferByPrice(price: Int, namespace: String?): Offer? {
        return offerDao.getOfferByPrice(namespaceOf(namespace), price)?.toDomain()
    }

    override suspend fun getOfferById(id: UUID, namespace: String?): Offer? {
        return offerDao.getOffer(namespaceOf(namespace), id)?.toDomain()
    }

    override suspend fun getOffer(namespace: String, id: UUID): Offer? {
        return offerDao.getOffer(namespace, id)?.toDomain()
    }

    override suspend fun getAllOffers(namespace: String?): List<Offer> {
        return offerDao.getOffersByNamespace(namespaceOf(namespace)).map { it.toDomain() }
    }

    override suspend fun updateOffer(updatedOffer: Offer): Offer {
        offerDao.update(updatedOffer.toEntity())
        return getOffer(updatedOffer.namespace, updatedOffer.id) ?: updatedOffer
    }

    override suspend fun deleteOffer(offer: Offer) {
        offerDao.deleteOffer(offer.namespace, offer.id)
    }

    override suspend fun deleteOfferById(offerId: UUID, namespace: String?) {
        offerDao.deleteOffer(namespaceOf(namespace), offerId)
    }

    override suspend fun deleteOffer(namespace: String, offerId: UUID) {
        offerDao.deleteOffer(namespace, offerId)
    }

    override suspend fun deleteOffersByNamespace(namespace: String) {
        offerTransitionRuleDao.deleteByNamespace(namespace)
        offerSettingDao.deleteByNamespace(namespace)
        offerDao.deleteByNamespace(namespace)
    }

    override suspend fun clearLocalOffers() {
        deleteOffersByNamespace(workerCredentials.currentNamespace())
    }

    override suspend fun getWorkerOfferCatalog(namespace: String?): List<Pair<Offer, OfferVerificationInfo>> {
        val scoped = namespace?.takeIf { it.isNotBlank() } ?: workerCredentials.currentNamespace()
        val profileResponse = apiService.getWorkerProfile(scoped)
        if (!profileResponse.isSuccessful) {
            val message =
                profileResponse.errorBody()?.toApiError()?.message ?: "Error fetching worker profile"
            throw Exception(message)
        }
        val offersHref = profileResponse.body()?.data
            ?.toWorkerProfile()
            ?.groups
            ?.firstOrNull { it.namespace == scoped }
            ?.offersHref
            ?.takeIf { it.isNotBlank() }
            ?: return emptyList()
        val response = apiService.getWorkerGroupOffers(offersHref, scoped)
        if (!response.isSuccessful) {
            val message =
                response.errorBody()?.toApiError()?.message ?: "Error fetching worker offers"
            throw Exception(message)
        }
        return response.body()?.data?.offers.orEmpty().map {
            it.toLocalOffer(scoped).toVerifiedPair()
        }
    }
}
