package com.onebingwa.app.successpatterns.application.ports.outbound

interface JoinedClusterOfferScope {
    fun hasJoinedClusters(): Boolean

    suspend fun offerCodes(): Set<String>
}
