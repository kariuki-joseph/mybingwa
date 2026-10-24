package com.onebingwa.app.testutil.fakes

import com.onebingwa.app.worker.domain.GroupMemberships
import com.onebingwa.app.worker.domain.GroupSubscription
import com.onebingwa.app.worker.domain.GroupSyncState
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeWorkerCredentialStore : WorkerCredentialPort {
    private val _memberships = MutableStateFlow<List<GroupSubscription>>(emptyList())
    private val syncing = mutableMapOf<String, GroupSyncState>()

    override fun memberships(): GroupMemberships =
        GroupMemberships.reconstitute(_memberships.value)

    override fun observeMemberships(): Flow<GroupMemberships> =
        _memberships.map { GroupMemberships.reconstitute(it) }

    override fun getMembership(namespace: String): GroupSubscription? =
        _memberships.value.firstOrNull { it.namespace == namespace }

    override fun getSyncState(namespace: String): GroupSyncState {
        val membership = getMembership(namespace)
        val live = syncing[namespace]
        return GroupSyncState(
            inFlight = live?.inFlight == true,
            lastSyncCursor = live?.lastSyncCursor ?: membership?.lastSyncCursor,
            lastSyncedAt = live?.lastSyncedAt ?: membership?.lastSyncedAt,
            lastError = live?.lastError,
        )
    }

    override fun getCredential(namespace: String?): String? {
        if (!namespace.isNullOrBlank()) {
            return getMembership(namespace)?.credential?.takeIf { it.isNotBlank() }
        }
        return _memberships.value.firstOrNull { !it.isConnect() }?.credential
            ?: _memberships.value.firstOrNull()?.credential
    }

    override fun hasCredential(): Boolean = _memberships.value.any { it.credential.isNotBlank() }

    override fun hasWorkerCredential(): Boolean =
        _memberships.value.any { !it.isConnect() && it.credential.isNotBlank() }

    override fun getNamespace(): String? =
        _memberships.value.firstOrNull { !it.isConnect() }?.namespace
            ?: _memberships.value.firstOrNull()?.namespace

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

    fun save(
        credential: String,
        namespace: String,
        clusterName: String,
        capabilities: List<String>,
    ) = save(
        credential,
        namespace,
        clusterName,
        capabilities,
        description = "",
        kind = com.onebingwa.app.worker.domain.MembershipKind.WORKER,
        webhookUrl = "",
    )

    override fun save(
        credential: String,
        namespace: String,
        clusterName: String,
        capabilities: List<String>,
        description: String,
        kind: com.onebingwa.app.worker.domain.MembershipKind,
        webhookUrl: String,
    ) {
        val current = getMembership(namespace)
        val resolvedDescription = description.trim().ifBlank { current?.description.orEmpty() }
        val membership = if (current == null) {
            GroupSubscription.create(
                namespace = namespace,
                groupName = clusterName,
                credential = credential,
                description = resolvedDescription,
                capabilities = capabilities,
                kind = kind,
                webhookUrl = webhookUrl,
            )
        } else {
            current.copy(
                credential = credential,
                groupName = clusterName,
                description = resolvedDescription,
                kind = kind,
                webhookUrl = webhookUrl.ifBlank { current.webhookUrl },
            ).withCapabilities(capabilities, created = true)
        }
        upsertMembership(membership)
    }

    override fun upsertMembership(membership: GroupSubscription) {
        _memberships.value =
            _memberships.value.filterNot { it.namespace == membership.namespace } + membership
    }

    override fun updateMembership(
        namespace: String,
        transform: (GroupSubscription) -> GroupSubscription,
    ) {
        val current = getMembership(namespace) ?: return
        upsertMembership(transform(current))
    }

    override fun removeMembership(namespace: String) {
        syncing.remove(namespace)
        _memberships.value = _memberships.value.filterNot { it.namespace == namespace }
    }

    override fun beginSync(namespace: String): Boolean {
        if (getSyncState(namespace).inFlight) return false
        syncing[namespace] = getSyncState(namespace).copy(inFlight = true, lastError = null)
        return true
    }

    override fun endSync(namespace: String, cursor: String?, error: String?) {
        val now = System.currentTimeMillis()
        val previous = getSyncState(namespace)
        syncing[namespace] = previous.copy(
            inFlight = false,
            lastSyncCursor = cursor ?: previous.lastSyncCursor,
            lastSyncedAt = if (error == null) now else previous.lastSyncedAt,
            lastError = error,
        )
        updateMembership(namespace) { membership ->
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
