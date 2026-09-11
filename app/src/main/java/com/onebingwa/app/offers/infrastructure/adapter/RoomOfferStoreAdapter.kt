package com.onebingwa.app.offers.infrastructure.adapter

import android.content.Context
import com.onebingwa.app.data.mappers.toApiError
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.offers.infrastructure.mapper.toEntity
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import com.onebingwa.app.offers.infrastructure.dao.OfferDao
import com.onebingwa.app.offers.infrastructure.dao.OfferSettingDao
import com.onebingwa.app.offers.infrastructure.dao.OfferTransitionRuleDao
import com.onebingwa.app.offers.infrastructure.request.OfferChannelDto
import com.onebingwa.app.offers.infrastructure.request.SyncOfferRequest
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.request.AddRemoteOfferRequest
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.domain.utils.Constants
import com.onebingwa.app.offers.infrastructure.workers.managers.OfferWorkManager
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import com.onebingwa.app.worker.domain.currentNamespace
import dagger.hilt.android.qualifiers.ApplicationContext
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
    @ApplicationContext private val context: Context,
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
        OfferWorkManager.scheduleSync(context)
    }

    override suspend fun addOfferRemote(offer: Offer) {
        val request = AddRemoteOfferRequest(
            id = offer.id.toString(),
            name = offer.name,
            ussdCode = offer.ussdCode,
            price = offer.price,
            tag = offer.tag,
            type = offer.type
        )
        val response = apiService.addOffer(request)

        if (!response.isSuccessful) {
            val message =
                response.errorBody()?.toApiError()?.message ?: "Error adding offer to server"
            throw Exception(message)
        }
    }

    override suspend fun remoteSync(offer: Offer) {
        try {
            val request = SyncOfferRequest(
                id = offer.id,
                name = offer.name,
                ussdCode = offer.ussdCode,
                price = offer.price,
                type = offer.type,
                tag = offer.tag,
                isActive = offer.isActive
            )

            val response = apiService.syncOffer(request)

            if (!response.isSuccessful) {
                val messages = response.errorBody().toApiError()?.message ?: "Error syncing offer"
                throw Exception(messages)
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun getOfferByPrice(price: Int, namespace: String?): Offer? {
        return offerDao.getOfferByPrice(namespaceOf(namespace), price)?.toDomain()
    }

    override suspend fun getDirtyOffers(): List<Offer> {
        return offerDao.getDirtyOffers().map { it.toDomain() }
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

    override suspend fun getRemoteOffers(channel: String?): List<Offer> {
        val response = apiService.getMyOffers(channel)
        if (!response.isSuccessful) {
            val messages =
                response.errorBody().toApiError()?.message ?: "Error fetching remote offers"
            throw Exception(messages)
        }
        return response.body()?.data?.map { it.toDomain() } ?: emptyList()
    }

    override suspend fun updateOffer(updatedOffer: Offer): Offer {
        val dirtyOffer = updatedOffer.copy(isDirty = true)
        offerDao.update(dirtyOffer.toEntity())
        OfferWorkManager.scheduleSync(context)
        return getOffer(updatedOffer.namespace, updatedOffer.id) ?: dirtyOffer
    }

    override suspend fun markOfferAsClean(id: UUID, namespace: String?) {
        offerDao.markAsClean(namespaceOf(namespace), id)
    }

    override fun createSubscriptionOffer(amount: Int): Offer {
        return Offer(
            id = UUID.randomUUID(),
            name = "Subscription",
            ussdCode = Constants.AIRTIME_SUBSCRIPTION_USSD_CODE,
            price = amount,
            type = OfferType.VOICE,
            isActive = true,
            namespace = workerCredentials.currentNamespace(),
        )
    }

    override suspend fun addChannelToOffer(offerId: UUID, channel: String) {
        val request = OfferChannelDto(channel = channel)
        val response = apiService.addOfferChannel(offerId.toString(), request)
        if (!response.isSuccessful) {
            val message =
                response.errorBody()?.toApiError()?.message ?: "Error adding channel to offer"
            throw Exception(message)
        }
    }

    override suspend fun removeChannelFromOffer(offerId: UUID, channel: String) {
        val request = OfferChannelDto(channel = channel)
        val response = apiService.removeOfferChannel(offerId.toString(), request)
        if (!response.isSuccessful) {
            val message =
                response.errorBody()?.toApiError()?.message ?: "Error removing channel from offer"
            throw Exception(message)
        }
    }

    override suspend fun deleteOffer(offer: Offer) {
        offerDao.deleteOffer(offer.namespace, offer.id)
        OfferWorkManager.scheduleDelete(context, offer.id)
    }

    override suspend fun deleteOfferById(offerId: UUID, namespace: String?) {
        offerDao.deleteOffer(namespaceOf(namespace), offerId)
        OfferWorkManager.scheduleDelete(context, offerId)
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

    override suspend fun deleteOfferRemote(offerId: UUID) {
        apiService.deleteOffer(offerId.toString())
    }

    override suspend fun getSignatureOffers(): List<Pair<Offer, OfferVerificationInfo>> {
        val response = apiService.getOffers()
        if (!response.isSuccessful) {
            val message =
                response.errorBody()?.toApiError()?.message ?: "Error fetching offers"
            throw Exception(message)
        }
        return response.body()?.data?.map { it.toDomain() } ?: emptyList()
    }
}
