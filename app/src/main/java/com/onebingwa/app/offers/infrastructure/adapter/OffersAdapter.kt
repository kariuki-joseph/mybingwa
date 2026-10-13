package com.onebingwa.app.offers.infrastructure.adapter

import android.util.Log
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.application.ports.inbound.OffersPort
import com.onebingwa.app.offers.application.ports.outbound.OfferStorePort
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.domain.GroupResourceId
import com.onebingwa.app.worker.domain.currentNamespace
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OffersAdapter @Inject constructor(
    private val offerStore: OfferStorePort,
    private val workerCredentials: WorkerCredentialPort,
) : OffersPort {
    override val myOffers: Flow<List<Offer>> = offerStore.offers

    override suspend fun getOffers(namespace: String?): List<Offer> =
        offerStore.getAllOffers(namespaceOf(namespace))

    override suspend fun getOffer(id: UUID, namespace: String?): Offer? =
        offerStore.getOffer(namespaceOf(namespace), id)

    override suspend fun saveOffer(offer: Offer) {
        offerStore.addOffer(bindNamespace(offer))
    }

    override suspend fun replaceOffer(offer: Offer) {
        offerStore.updateOffer(bindNamespace(offer))
    }

    override suspend fun updateOffer(offer: Offer): Offer =
        offerStore.updateOffer(bindNamespace(offer))

    override suspend fun deleteOffer(offer: Offer) {
        offerStore.deleteOffer(offer)
    }

    override suspend fun clearLocalClusterOffers() {
        offerStore.deleteOffersByNamespace(workerCredentials.currentNamespace())
    }

    override suspend fun clearOffersByIds(offerIds: Collection<String>) {
        for (raw in offerIds) {
            val key = GroupResourceId.parse(raw) ?: continue
            if (key.namespaced) {
                offerStore.deleteOffer(key.namespace, key.offerId)
            } else {
                offerStore.deleteOfferById(key.offerId)
            }
        }
    }

    override suspend fun clearOffersByNamespace(namespace: String) {
        if (namespace.isBlank()) return
        offerStore.deleteOffersByNamespace(namespace)
    }

    override suspend fun findLocalById(offerId: String): Offer? {
        val key = GroupResourceId.parse(offerId) ?: return null
        return if (key.namespaced) {
            offerStore.getOffer(key.namespace, key.offerId)
        } else {
            offerStore.getOfferById(key.offerId)
        }
    }

    override suspend fun findByCode(code: String, namespace: String?): Offer? =
        offerStore.findByCode(code, namespaceOf(namespace))

    override suspend fun findExistingByCodeAndAmount(code: String, amount: Int): Offer? {
        val needle = code.trim()
        if (needle.isEmpty()) return null
        return offerStore.getAllOffers().firstOrNull {
            it.code.equals(needle, ignoreCase = true)
        }
    }

    override suspend fun syncSavedOffers(offerCode: String?, namespace: String?) {
        val scoped = namespaceOf(namespace)
        Log.i(
            "OffersAdapter",
            "Syncing saved offers (hintedOfferCode=$offerCode namespace=$scoped)",
        )
        workerCredentials.getMembership(scoped)
        // sync and save the offers associated with this code
    }

    private fun namespaceOf(explicit: String?): String =
        explicit?.takeIf { it.isNotBlank() } ?: workerCredentials.currentNamespace()

    private fun bindNamespace(offer: Offer): Offer {
        if (offer.namespace.isNotBlank()) return offer
        return offer.copy(namespace = workerCredentials.currentNamespace())
    }
}
