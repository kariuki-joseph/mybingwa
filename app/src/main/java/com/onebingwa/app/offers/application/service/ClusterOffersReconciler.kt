package com.onebingwa.app.offers.application.service

import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.offers.application.ports.outbound.OfferStorePort
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClusterOffersReconciler @Inject constructor(
    private val api: ApiService,
    private val offers: OfferStorePort,
    private val credentials: WorkerCredentialPort,
) {
    private val etags = ConcurrentHashMap<String, String>()

    suspend fun execute(clusterId: String? = null) {
        for (id in targets(clusterId)) {
            val response = api.getClusterOffersDocument(id, etags[id])
            if (response.code() == 304) continue
            if (!response.isSuccessful) {
                val message = response.errorBody()?.toApiError()?.message ?: "Failed to fetch cluster offers"
                throw Exception(message)
            }
            val document = response.body()?.data ?: continue
            offers.replaceOffers(id, document.offers.map { it.toDomain(id) })
            response.headers()["ETag"]?.takeIf { it.isNotBlank() }?.let { etags[id] = it }
        }
    }

    private fun targets(clusterId: String?): List<String> {
        val explicit = clusterId?.trim().orEmpty()
        if (explicit.isNotEmpty()) return listOf(explicit)
        return credentials.memberships().toList()
            .filter { !it.isConnect() && it.namespace.isNotBlank() }
            .map { it.namespace }
            .distinct()
    }
}
