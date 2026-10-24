package com.onebingwa.app.successpatterns.infrastructure.adapters.outbound.scope

import com.onebingwa.app.offers.application.ports.outbound.OfferStorePort
import com.onebingwa.app.successpatterns.application.ports.outbound.JoinedClusterOfferScope
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JoinedClusterOfferScopeAdapter @Inject constructor(
    private val workerCredentials: WorkerCredentialPort,
    private val offerStore: OfferStorePort,
) : JoinedClusterOfferScope {
    override fun hasJoinedClusters(): Boolean = joinedNamespaces().isNotEmpty()

    override suspend fun offerCodes(): Set<String> {
        val codes = LinkedHashSet<String>()
        for (namespace in joinedNamespaces()) {
            offerStore.getAllOffers(namespace).forEach { offer ->
                val code = offer.code.trim()
                if (code.isNotEmpty()) {
                    codes.add(code)
                }
            }
        }
        return codes
    }

    private fun joinedNamespaces(): List<String> =
        workerCredentials.memberships().toList()
            .asSequence()
            .filter { membership -> !membership.isConnect() && membership.namespace.isNotBlank() }
            .map { it.namespace }
            .distinct()
            .toList()
}
