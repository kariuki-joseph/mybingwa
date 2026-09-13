package com.onebingwa.app.worker.domain

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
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
        )
        if (existing != null) {
            offers.clearOffersByIds(existing.offerIds)
        }
        if (enrollment.canDownloadOffers()) {
            val downloaded = groupJoin.downloadGroupOffers(enrollment.namespace)
            persistOffers(enrollment.namespace, downloaded)
        }
        pullProfile(enrollment.namespace)
    }

    suspend fun syncGroup(namespace: String, offerCode: String? = null) {
        mutex(namespace).withLock {
            if (!credentials.beginSync(namespace)) return
            try {
                val membership = credentials.getMembership(namespace) ?: return
                val remotes = groupJoin.downloadGroupOffers(namespace)
                refreshPartition(membership, remotes, offerCode)
                pullProfile(namespace)
                credentials.endSync(namespace, cursor = offerCode)
            } catch (error: Exception) {
                credentials.endSync(namespace, error = error.message)
                throw error
            }
        }
    }

    suspend fun syncAll(offerCode: String? = null) {
        credentials.getMemberships().forEach { membership ->
            runCatching { syncGroup(membership.namespace, offerCode) }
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

    private suspend fun pullProfile(namespace: String) {
        val profile = groupJoin.downloadGroupProfile(namespace) ?: return
        credentials.updateMembership(namespace) { membership ->
            membership.reviseFromProfile(
                groupName = profile.groupName.ifBlank { membership.groupName },
                description = profile.description.trim().ifBlank { membership.description },
                capabilityTokens = profile.capabilities,
            )
        }
        profile.groups.forEach { summary ->
            if (summary.namespace == namespace) return@forEach
            credentials.updateMembership(summary.namespace) { membership ->
                membership.copy(
                    groupName = summary.name.ifBlank { membership.groupName },
                    description = summary.description.trim().ifBlank { membership.description },
                )
            }
        }
    }

    private suspend fun persistOffers(
        namespace: String,
        remotes: List<Pair<Offer, OfferVerificationInfo>>,
    ) {
        val ids = linkedSetOf<String>()
        remotes.forEach { (offer, verification) ->
            val namespaced = offer.copy(namespace = namespace)
            offers.createVerified(
                namespaced,
                verification.copy(offerId = namespaced.id, namespace = namespace),
            )
            ids += GroupResourceId.encode(namespace, namespaced.id)
        }
        credentials.updateMembership(namespace) { it.copy(offerIds = ids) }
    }

    private suspend fun refreshPartition(
        membership: GroupSubscription,
        remotes: List<Pair<Offer, OfferVerificationInfo>>,
        offerCode: String?,
    ) {
        val remoteByCode = remotes.associateBy { (_, verification) ->
            verification.code.trim().lowercase()
        }
        val kept = linkedSetOf<String>()
        for (offerId in membership.offerIds) {
            val local = offers.findLocalById(offerId) ?: continue
            val localVerification = offers.findVerificationByOfferId(local.id, local.namespace)
                ?: continue
            val localCode = localVerification.code.trim().lowercase()
            val remote = remoteByCode[localCode] ?: continue
            val (remoteOffer, remoteVerification) = remote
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
        remotes.forEach { (offer, verification) ->
            val code = verification.code.trim().lowercase()
            val already = membership.offerIds.any { id ->
                val local = offers.findLocalById(id) ?: return@any false
                offers.findVerificationByOfferId(local.id, local.namespace)
                    ?.code?.trim()?.lowercase() == code
            }
            if (!already) {
                val namespaced = offer.copy(namespace = membership.namespace)
                offers.createVerified(
                    namespaced,
                    verification.copy(offerId = namespaced.id, namespace = membership.namespace),
                )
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
