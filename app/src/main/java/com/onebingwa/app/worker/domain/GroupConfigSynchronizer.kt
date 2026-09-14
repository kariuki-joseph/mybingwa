package com.onebingwa.app.worker.domain

import com.onebingwa.app.offers.domain.model.LocalOffer
import com.onebingwa.app.offers.infrastructure.mapper.toVerifiedPair
import com.onebingwa.app.ports.inbound.OffersPort
import com.onebingwa.app.ports.outbound.GroupJoinPort
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Syncs one group's config into that group's namespace partition only.
 * Namespace A in-flight / last-sync / offers never overwrite namespace B.
 */
@Singleton
class GroupConfigSynchronizer @Inject constructor(
    private val groupJoin: GroupJoinPort,
    private val offers: OffersPort,
    private val credentials: WorkerCredentialPort,
) {
    private val locks = ConcurrentHashMap<String, Mutex>()

    suspend fun applyEnrollment(enrollment: GroupEnrollment) {
        val existing = credentials.getMembership(enrollment.namespace)
        credentials.save(
            credential = enrollment.credential,
            namespace = enrollment.namespace,
            clusterName = enrollment.clusterName,
            capabilities = enrollment.serializedCapabilities(),
            description = enrollment.description,
            kind = enrollment.kind,
            webhookUrl = enrollment.webhookUrl,
        )
        if (existing != null) {
            offers.clearOffersByIds(existing.offerIds)
        }
        if (!enrollment.isConnect()) {
            val profile = pullProfile(enrollment.namespace)
            val offersHref = offersHrefFor(profile, enrollment.namespace)
            if (offersHref != null) {
                persistOffers(
                    enrollment.namespace,
                    groupJoin.downloadGroupOffers(offersHref, enrollment.namespace),
                )
            }
        }
    }

    suspend fun syncGroup(namespace: String, offerCode: String? = null) {
        mutex(namespace).withLock {
            val membership = credentials.getMembership(namespace) ?: return
            if (membership.isConnect()) return
            if (!credentials.beginSync(namespace)) return
            try {
                val profile = pullProfile(namespace)
                val offersHref = offersHrefFor(profile, namespace)
                if (offersHref != null) {
                    val remotes = groupJoin.downloadGroupOffers(offersHref, namespace)
                    refreshPartition(membership, remotes, offerCode)
                }
                credentials.endSync(namespace, cursor = offerCode)
            } catch (error: Exception) {
                credentials.endSync(namespace, error = error.message)
                throw error
            }
        }
    }

    suspend fun syncAll(offerCode: String? = null) {
        credentials.getMemberships().forEach { membership ->
            if (!membership.isConnect()) {
                runCatching { syncGroup(membership.namespace, offerCode) }
            }
        }
    }

    /** Pulls `/worker/me` for name, description, and capabilities. Does not rescan offers. */
    suspend fun refreshProfiles(namespace: String? = null) {
        val ids = if (!namespace.isNullOrBlank()) {
            listOf(namespace)
        } else {
            credentials.getMemberships().map { it.namespace }
        }
        ids.forEach { id ->
            if (credentials.getMembership(id)?.isConnect() == true) return@forEach
            mutex(id).withLock {
                pullProfile(id)
            }
        }
    }

    suspend fun unsubscribe(namespace: String) {
        mutex(namespace).withLock {
            groupJoin.leaveGroup(namespace)
            offers.clearOffersByNamespace(namespace)
            val membership = credentials.getMembership(namespace)
            if (membership != null) {
                offers.clearOffersByIds(membership.offerIds)
            }
            credentials.removeMembership(namespace)
        }
        locks.remove(namespace)
    }

    private suspend fun pullProfile(namespace: String): GroupWorkerProfile? {
        val profile = groupJoin.downloadGroupProfile(namespace) ?: return null
        profile.groups.forEach { group ->
            if (group.namespace.isBlank()) return@forEach
            credentials.updateMembership(group.namespace) { membership ->
                membership.reviseFromProfile(
                    groupName = group.name.ifBlank { membership.groupName },
                    description = group.description.trim().ifBlank { membership.description },
                    capabilityTokens = group.capabilities,
                    routingAmounts = emptyList(),
                    offerSellPrices = emptyList(),
                )
            }
        }
        return profile
    }

    private fun offersHrefFor(profile: GroupWorkerProfile?, namespace: String): String? {
        return profile?.groups
            ?.firstOrNull { it.namespace == namespace }
            ?.offersHref
            ?.takeIf { it.isNotBlank() }
    }

    private suspend fun persistOffers(
        namespace: String,
        remotes: List<LocalOffer>,
    ) {
        val ids = linkedSetOf<String>()
        remotes.forEach { local ->
            val namespaced = local.copy(namespace = namespace)
            val (offer, verification) = namespaced.toVerifiedPair()
            offers.createVerified(offer, verification)
            ids += GroupResourceId.encode(namespace, namespaced.id)
        }
        credentials.updateMembership(namespace) { it.copy(offerIds = ids) }
    }

    private suspend fun refreshPartition(
        membership: GroupSubscription,
        remotes: List<LocalOffer>,
        offerCode: String?,
    ) {
        val remoteById = remotes.associateBy { it.id }
        val kept = linkedSetOf<String>()
        for (offerId in membership.offerIds) {
            val local = offers.findLocalById(offerId) ?: continue
            val remote = remoteById[local.id] ?: continue
            val (remoteOffer, remoteVerification) = remote
                .copy(namespace = membership.namespace)
                .toVerifiedPair()
            offers.replaceVerified(
                local.copy(
                    ussdCode = remoteOffer.ussdCode,
                    type = remoteOffer.type,
                    namespace = membership.namespace,
                ),
                remoteVerification.copy(offerId = local.id, namespace = membership.namespace),
            )
            kept += GroupResourceId.encode(membership.namespace, local.id)
        }
        remotes.forEach { remote ->
            val already = membership.offerIds.any { id ->
                val local = offers.findLocalById(id) ?: return@any false
                local.id == remote.id
            }
            if (!already) {
                val namespaced = remote.copy(namespace = membership.namespace)
                val (offer, verification) = namespaced.toVerifiedPair()
                offers.createVerified(offer, verification)
                kept += GroupResourceId.encode(membership.namespace, namespaced.id)
            }
        }
        val removed = membership.offerIds - kept
        if (removed.isNotEmpty()) {
            offers.clearOffersByIds(removed)
        }
        credentials.updateMembership(membership.namespace) {
            it.copy(offerIds = kept)
        }
        offerCode // logged by caller
    }

    private fun mutex(namespace: String): Mutex = locks.getOrPut(namespace) { Mutex() }
}
