package com.onebingwa.app.offers.domain.usecase

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.application.ports.outbound.OfferStorePort
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.domain.currentNamespace
import java.util.UUID
import javax.inject.Inject

/**
 * Looks up a locally cached offer by catalog [offerId] (UUID) only.
 */
class ResolveOfferUseCase @Inject constructor(
    private val credentials: WorkerCredentialPort,
    private val offers: OfferStorePort,
) {
    suspend operator fun invoke(
        offerId: String? = null,
        namespace: String? = null,
    ): Offer? {
        val scoped = scopedNamespace(namespace)
        val id = offerId?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val uuid = runCatching { UUID.fromString(id) }.getOrNull() ?: return null
        val byNs = scoped?.let { offers.getOffer(it, uuid) }
        if (byNs != null) return byNs
        return offers.getOfferById(uuid, scoped)
    }

    private fun scopedNamespace(namespace: String?): String? {
        val explicit = namespace?.trim().orEmpty()
        if (explicit.isNotEmpty()) {
            return credentials.getMembership(explicit)?.namespace
        }
        return credentials.currentNamespace().takeIf { it.isNotBlank() }
    }
}
