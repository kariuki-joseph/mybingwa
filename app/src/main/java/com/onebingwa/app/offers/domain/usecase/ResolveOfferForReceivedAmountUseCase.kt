package com.onebingwa.app.offers.domain.usecase

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.ports.outbound.OfferStorePort
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.domain.currentNamespace
import javax.inject.Inject

/**
 * Resolves the offer for a received M-Pesa amount from that namespace's
 * locally synced offer catalog. Matching uses [Offer.price].
 *
 * [namespace] is the joined group's external namespace. When omitted, the
 * current membership namespace is used so callers do not have to thread it.
 */
class ResolveOfferForReceivedAmountUseCase @Inject constructor(
    private val credentials: WorkerCredentialPort,
    private val offers: OfferStorePort,
) {
    suspend operator fun invoke(amount: Int, namespace: String? = null): Offer? {
        val scoped = scopedNamespace(namespace) ?: return null
        return offers.getAllOffers(scoped).firstOrNull { offer ->
            offer.price == amount && offer.namespace == scoped
        }
    }

    private fun scopedNamespace(namespace: String?): String? {
        val explicit = namespace?.trim().orEmpty()
        if (explicit.isNotEmpty()) {
            return credentials.getMembership(explicit)?.namespace
        }
        return credentials.currentNamespace().takeIf { it.isNotBlank() }
    }
}
