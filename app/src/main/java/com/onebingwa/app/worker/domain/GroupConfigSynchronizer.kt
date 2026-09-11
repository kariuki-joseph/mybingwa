package com.onebingwa.app.worker.domain

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import com.onebingwa.app.offers.domain.port.inbound.OffersPort
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Syncs one group's config into that group's partition only.
 * Group A in-flight / last-sync / offers never overwrite group B.
 */
@Singleton
class GroupConfigSynchronizer @Inject constructor(
    private val groupJoin: GroupJoinPort,
    private val offers: OffersPort,
    private val credentials: WorkerCredentialPort,
) {
    private val locks = ConcurrentHashMap<String, Mutex>()

    suspend fun applyEnrollment(enrollment: GroupEnrollment) {
        val existing = credentials.getMembership(enrollment.clusterId)
        credentials.save(
            credential = enrollment.credential,
            clusterId = enrollment.clusterId,
            clusterName = enrollment.clusterName,
            capabilities = enrollment.capabilities,
            description = enrollment.description,
        )
        if (existing != null) {
            offers.clearOffersByIds(existing.offerIds)
        }
        if (ClusterCapability.RUN_USSD in enrollment.capabilities) {
            val downloaded = groupJoin.downloadGroupOffers(enrollment.clusterId)
            persistOffers(enrollment.clusterId, downloaded)
        }
        pullProfile(enrollment.clusterId)
    }

    suspend fun syncGroup(groupId: String, offerCode: String? = null) {
        mutex(groupId).withLock {
            if (!credentials.beginSync(groupId)) return
            try {
                val membership = credentials.getMembership(groupId) ?: return
                val remotes = groupJoin.downloadGroupOffers(groupId)
                refreshPartition(membership, remotes, offerCode)
                pullProfile(groupId)
                credentials.endSync(groupId, cursor = offerCode)
            } catch (error: Exception) {
                credentials.endSync(groupId, error = error.message)
                throw error
            }
        }
    }

    suspend fun syncAll(offerCode: String? = null) {
        credentials.getMemberships().forEach { membership ->
            runCatching { syncGroup(membership.groupId, offerCode) }
        }
    }

    /** Pulls `/worker/me` for name, description, and capabilities. Does not rescan offers. */
    suspend fun refreshProfiles(groupId: String? = null) {
        val ids = if (!groupId.isNullOrBlank()) {
            listOf(groupId)
        } else {
            credentials.getMemberships().map { it.groupId }
        }
        ids.forEach { id ->
            mutex(id).withLock {
                pullProfile(id)
            }
        }
    }

    suspend fun unsubscribe(groupId: String) {
        mutex(groupId).withLock {
            groupJoin.leaveGroup(groupId)
            offers.clearOffersByNamespace(groupId)
            val membership = credentials.getMembership(groupId)
            if (membership != null) {
                offers.clearOffersByIds(membership.offerIds)
            }
            credentials.removeMembership(groupId)
        }
        locks.remove(groupId)
    }

    private suspend fun pullProfile(groupId: String) {
        val profile = groupJoin.downloadGroupProfile(groupId) ?: return
        credentials.updateMembership(groupId) { membership ->
            membership.copy(
                groupName = profile.groupName.ifBlank { membership.groupName },
                description = profile.description.trim().ifBlank { membership.description },
                capabilities = profile.capabilities.ifEmpty { membership.capabilities },
            )
        }
        profile.groups.forEach { summary ->
            if (summary.groupId == groupId) return@forEach
            credentials.updateMembership(summary.groupId) { membership ->
                membership.copy(
                    groupName = summary.name.ifBlank { membership.groupName },
                    description = summary.description.trim().ifBlank { membership.description },
                )
            }
        }
    }

    private suspend fun persistOffers(
        groupId: String,
        remotes: List<Pair<Offer, OfferVerificationInfo>>,
    ) {
        val ids = linkedSetOf<String>()
        remotes.forEach { (offer, verification) ->
            val namespaced = offer.copy(namespace = groupId)
            offers.createVerified(
                namespaced,
                verification.copy(offerId = namespaced.id, namespace = groupId),
            )
            ids += GroupResourceId.encode(groupId, namespaced.id)
        }
        credentials.updateMembership(groupId) { it.copy(offerIds = ids) }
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
                    isVerified = true,
                    namespace = membership.groupId,
                ),
                remoteVerification.copy(offerId = local.id, namespace = membership.groupId),
            )
            kept += GroupResourceId.encode(membership.groupId, local.id)
        }
        remotes.forEach { (offer, verification) ->
            val code = verification.code.trim().lowercase()
            val already = membership.offerIds.any { id ->
                val local = offers.findLocalById(id) ?: return@any false
                offers.findVerificationByOfferId(local.id, local.namespace)
                    ?.code?.trim()?.lowercase() == code
            }
            if (!already) {
                val namespaced = offer.copy(namespace = membership.groupId)
                offers.createVerified(
                    namespaced,
                    verification.copy(offerId = namespaced.id, namespace = membership.groupId),
                )
                kept += GroupResourceId.encode(membership.groupId, namespaced.id)
            }
        }
        val removed = membership.offerIds - kept
        if (removed.isNotEmpty()) {
            offers.clearOffersByIds(removed)
        }
        credentials.updateMembership(membership.groupId) {
            it.copy(offerIds = kept)
        }
        offerCode // logged by caller
    }

    private fun mutex(groupId: String): Mutex = locks.getOrPut(groupId) { Mutex() }
}
