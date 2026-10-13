package com.onebingwa.app.worker.application.ports.outbound

import com.onebingwa.app.worker.domain.GroupMemberships
import com.onebingwa.app.worker.domain.GroupSubscription
import com.onebingwa.app.worker.domain.GroupSyncState
import com.onebingwa.app.worker.domain.MembershipKind
import kotlinx.coroutines.flow.Flow

interface WorkerCredentialPort {
    fun memberships(): GroupMemberships

    fun observeMemberships(): Flow<GroupMemberships>

    fun getMemberships(): List<GroupSubscription> = memberships().toList()

    fun getMembership(namespace: String): GroupSubscription?

    fun getSyncState(namespace: String): GroupSyncState

    fun getCredential(namespace: String? = null): String?

    fun hasCredential(): Boolean

    /** True when at least one non-connect (worker) membership has a credential. */
    fun hasWorkerCredential(): Boolean =
        getMemberships().any { !it.isConnect() && it.credential.isNotBlank() }

    /** Current (first) membership namespace, or null when not joined. */
    fun getNamespace(): String?

    fun getClusterName(): String?

    fun observeClusterName(): Flow<String?>

    /** Adds or updates one group. Other group partitions stay intact. */
    fun save(
        credential: String,
        namespace: String,
        clusterName: String,
        capabilities: List<String>,
        description: String = "",
        kind: MembershipKind = MembershipKind.WORKER,
        webhookUrl: String = "",
    )

    fun upsertMembership(membership: GroupSubscription)

    fun updateMembership(namespace: String, transform: (GroupSubscription) -> GroupSubscription)

    fun removeMembership(namespace: String)

    fun beginSync(namespace: String): Boolean

    fun endSync(namespace: String, cursor: String? = null, error: String? = null)

    fun clear()
}
