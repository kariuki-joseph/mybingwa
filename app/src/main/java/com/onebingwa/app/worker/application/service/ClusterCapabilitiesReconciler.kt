package com.onebingwa.app.worker.application.service

import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClusterCapabilitiesReconciler @Inject constructor(
    private val api: ApiService,
    private val credentials: WorkerCredentialPort,
) {
    private val etags = ConcurrentHashMap<String, String>()

    suspend fun execute(clusterId: String? = null) {
        for (id in targets(clusterId)) {
            val response = api.getClusterCapabilities(id, etags[id])
            if (response.code() == 304) continue
            if (!response.isSuccessful) {
                val message = response.errorBody()?.toApiError()?.message
                    ?: "Failed to fetch cluster capabilities"
                throw Exception(message)
            }
            val document = response.body()?.data ?: continue
            credentials.updateMembership(id) { membership ->
                membership.reviseFromProfile(
                    groupName = membership.groupName,
                    description = membership.description,
                    capabilityTokens = document.capabilities,
                )
            }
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
