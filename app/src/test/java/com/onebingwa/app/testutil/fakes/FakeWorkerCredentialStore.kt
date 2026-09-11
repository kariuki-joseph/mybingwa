package com.onebingwa.app.testutil.fakes

import com.onebingwa.app.worker.domain.GroupSubscription
import com.onebingwa.app.worker.domain.GroupSyncState
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class FakeWorkerCredentialStore : WorkerCredentialPort {
    private val _memberships = MutableStateFlow<List<GroupSubscription>>(emptyList())
    private val syncing = mutableMapOf<String, GroupSyncState>()

    override fun getMemberships(): List<GroupSubscription> = _memberships.value

    override fun observeMemberships(): Flow<List<GroupSubscription>> = _memberships.asStateFlow()

    override fun getMembership(groupId: String): GroupSubscription? =
        _memberships.value.firstOrNull { it.groupId == groupId }

    override fun getSyncState(groupId: String): GroupSyncState {
        val membership = getMembership(groupId)
        val live = syncing[groupId]
        return GroupSyncState(
            inFlight = live?.inFlight == true,
            lastSyncCursor = live?.lastSyncCursor ?: membership?.lastSyncCursor,
            lastSyncedAt = live?.lastSyncedAt ?: membership?.lastSyncedAt,
            lastError = live?.lastError,
        )
    }

    override fun getCredential(groupId: String?): String? {
        if (!groupId.isNullOrBlank()) {
            return getMembership(groupId)?.credential?.takeIf { it.isNotBlank() }
        }
        return _memberships.value.firstOrNull()?.credential
    }

    override fun hasCredential(): Boolean = _memberships.value.any { it.credential.isNotBlank() }

    override fun getClusterId(): String? = _memberships.value.firstOrNull()?.groupId

    override fun getClusterName(): String? =
        _memberships.value.map { it.groupName }.filter { it.isNotBlank() }
            .takeIf { it.isNotEmpty() }
            ?.joinToString(" · ")

    override fun observeClusterName(): Flow<String?> =
        _memberships.map { memberships ->
            memberships.map { it.groupName }.filter { it.isNotBlank() }
                .takeIf { it.isNotEmpty() }
                ?.joinToString(" · ")
        }

    override fun getCapabilities(): List<String> =
        _memberships.value.flatMap { it.capabilities }.distinct()

    override fun observeCapabilities(): Flow<List<String>> =
        _memberships.map { memberships -> memberships.flatMap { it.capabilities }.distinct() }

    fun save(
        credential: String,
        clusterId: String,
        clusterName: String,
        capabilities: List<String>,
    ) = save(credential, clusterId, clusterName, capabilities, "")

    override fun save(
        credential: String,
        clusterId: String,
        clusterName: String,
        capabilities: List<String>,
        description: String,
    ) {
        val current = getMembership(clusterId)
        val resolvedDescription = description.trim().ifBlank { current?.description.orEmpty() }
        upsertMembership(
            (current ?: GroupSubscription(
                groupId = clusterId,
                groupName = clusterName,
                credential = credential,
                description = resolvedDescription,
                capabilities = capabilities,
            )).copy(
                credential = credential,
                groupName = clusterName,
                description = resolvedDescription,
                capabilities = capabilities,
            ),
        )
    }

    override fun upsertMembership(membership: GroupSubscription) {
        _memberships.value = _memberships.value.filterNot { it.groupId == membership.groupId } + membership
    }

    override fun updateMembership(
        groupId: String,
        transform: (GroupSubscription) -> GroupSubscription,
    ) {
        val current = getMembership(groupId) ?: return
        upsertMembership(transform(current))
    }

    override fun removeMembership(groupId: String) {
        syncing.remove(groupId)
        _memberships.value = _memberships.value.filterNot { it.groupId == groupId }
    }

    override fun beginSync(groupId: String): Boolean {
        if (getSyncState(groupId).inFlight) return false
        syncing[groupId] = getSyncState(groupId).copy(inFlight = true, lastError = null)
        return true
    }

    override fun endSync(groupId: String, cursor: String?, error: String?) {
        val now = System.currentTimeMillis()
        val previous = getSyncState(groupId)
        syncing[groupId] = previous.copy(
            inFlight = false,
            lastSyncCursor = cursor ?: previous.lastSyncCursor,
            lastSyncedAt = if (error == null) now else previous.lastSyncedAt,
            lastError = error,
        )
        updateMembership(groupId) { membership ->
            membership.copy(
                lastSyncCursor = cursor ?: membership.lastSyncCursor,
                lastSyncedAt = if (error == null) now else membership.lastSyncedAt,
            )
        }
    }

    override fun clear() {
        syncing.clear()
        _memberships.value = emptyList()
    }

    fun reset() = clear()
}
