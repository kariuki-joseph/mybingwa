package com.onebingwa.app.worker.infrastructure

import com.onebingwa.app.data.local.preferences.EncryptedPreferencesManager
import com.onebingwa.app.worker.domain.GroupMembershipCodec
import com.onebingwa.app.worker.domain.GroupSubscription
import com.onebingwa.app.worker.domain.GroupSyncState
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureWorkerStoreAdapter @Inject constructor(
    private val prefs: EncryptedPreferencesManager,
) : WorkerCredentialPort {

    private val _memberships = MutableStateFlow(readMemberships())
    private val syncing = ConcurrentHashMap<String, GroupSyncState>()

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
        return _memberships.value.firstOrNull()?.credential?.takeIf { it.isNotBlank() }
    }

    override fun hasCredential(): Boolean = _memberships.value.any { it.credential.isNotBlank() }

    override fun getClusterId(): String? = _memberships.value.firstOrNull()?.groupId

    override fun getClusterName(): String? = joinedNames(_memberships.value)

    override fun observeClusterName(): Flow<String?> =
        _memberships.map { joinedNames(it) }

    override fun getCapabilities(): List<String> = unionCapabilities(_memberships.value)

    override fun observeCapabilities(): Flow<List<String>> =
        _memberships.map { unionCapabilities(it) }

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
                capabilities = capabilities.map { it.trim() }.filter { it.isNotBlank() },
            ),
        )
    }

    override fun upsertMembership(membership: GroupSubscription) {
        val next = _memberships.value
            .filterNot { it.groupId == membership.groupId } + membership
        persist(next)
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
        persist(_memberships.value.filterNot { it.groupId == groupId })
    }

    override fun beginSync(groupId: String): Boolean {
        val current = getSyncState(groupId)
        if (current.inFlight) return false
        syncing[groupId] = current.copy(inFlight = true, lastError = null)
        return true
    }

    override fun endSync(groupId: String, cursor: String?, error: String?) {
        val previous = getSyncState(groupId)
        val now = System.currentTimeMillis()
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
        persist(emptyList())
    }

    private fun persist(memberships: List<GroupSubscription>) {
        prefs.putString(KEY_MEMBERSHIPS, GroupMembershipCodec.encode(memberships))
        val first = memberships.firstOrNull()
        if (first == null) {
            prefs.remove(KEY_CREDENTIAL)
            prefs.remove(KEY_CLUSTER_ID)
            prefs.remove(KEY_CLUSTER_NAME)
            prefs.remove(KEY_CAPABILITIES)
            prefs.remove(KEY_GROUP_ID)
            prefs.remove(KEY_GROUP_NAME)
        } else {
            prefs.putString(KEY_CREDENTIAL, first.credential)
            prefs.putString(KEY_CLUSTER_ID, first.groupId)
            prefs.putString(KEY_CLUSTER_NAME, first.groupName)
            prefs.putString(KEY_CAPABILITIES, first.capabilities.joinToString(","))
            prefs.remove(KEY_GROUP_ID)
            prefs.remove(KEY_GROUP_NAME)
        }
        _memberships.value = memberships
    }

    private fun readMemberships(): List<GroupSubscription> {
        val stored = GroupMembershipCodec.decode(prefs.getString(KEY_MEMBERSHIPS))
        if (stored.isNotEmpty()) return stored
        return GroupMembershipCodec.fromLegacy(
            credential = prefs.getString(KEY_CREDENTIAL),
            clusterId = prefs.getString(KEY_CLUSTER_ID),
            groupId = prefs.getString(KEY_GROUP_ID),
            clusterName = prefs.getString(KEY_CLUSTER_NAME),
            groupName = prefs.getString(KEY_GROUP_NAME),
            capabilitiesCsv = prefs.getString(KEY_CAPABILITIES),
        )
    }

    private fun joinedNames(memberships: List<GroupSubscription>): String? =
        memberships.map { it.groupName.trim() }
            .filter { it.isNotBlank() }
            .takeIf { it.isNotEmpty() }
            ?.joinToString(" · ")

    private fun unionCapabilities(memberships: List<GroupSubscription>): List<String> =
        memberships.flatMap { it.capabilities }.distinct()

    companion object {
        private const val KEY_MEMBERSHIPS = "worker_group_memberships"
        private const val KEY_CREDENTIAL = "worker_device_credential"
        private const val KEY_CLUSTER_ID = "worker_cluster_id"
        private const val KEY_CLUSTER_NAME = "worker_cluster_name"
        private const val KEY_CAPABILITIES = "worker_cluster_capabilities"
        private const val KEY_GROUP_ID = "worker_group_id"
        private const val KEY_GROUP_NAME = "worker_group_name"
    }
}
