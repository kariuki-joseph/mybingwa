package com.onebingwa.app.worker.domain

import kotlinx.coroutines.flow.Flow

interface WorkerCredentialPort {
    fun getMemberships(): List<GroupSubscription>

    fun observeMemberships(): Flow<List<GroupSubscription>>

    fun getMembership(groupId: String): GroupSubscription?

    fun getSyncState(groupId: String): GroupSyncState

    fun getCredential(groupId: String? = null): String?

    fun hasCredential(): Boolean

    fun getClusterId(): String?

    fun getClusterName(): String?

    fun observeClusterName(): Flow<String?>

    fun getCapabilities(): List<String>

    fun observeCapabilities(): Flow<List<String>>

    fun canRunUssd(): Boolean =
        getMemberships().isEmpty() ||
            getMemberships().any { ClusterCapability.RUN_USSD in it.capabilities }

    fun canSendMessages(): Boolean =
        getMemberships().isEmpty() ||
            getMemberships().any { ClusterCapability.SEND_MESSAGES in it.capabilities }

    /** True when a joined group explicitly requires SMS send (`send_messages`). */
    fun requiresSendMessages(): Boolean =
        getMemberships().any { ClusterCapability.SEND_MESSAGES in it.capabilities }

    /** Adds or updates one group. Other group partitions stay intact. */
    fun save(
        credential: String,
        clusterId: String,
        clusterName: String,
        capabilities: List<String>,
        description: String = "",
    )

    fun upsertMembership(membership: GroupSubscription)

    fun updateMembership(groupId: String, transform: (GroupSubscription) -> GroupSubscription)

    fun removeMembership(groupId: String)

    fun beginSync(groupId: String): Boolean

    fun endSync(groupId: String, cursor: String? = null, error: String? = null)

    fun clear()
}
