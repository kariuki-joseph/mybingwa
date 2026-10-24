package com.onebingwa.app.worker.infrastructure.adapters

import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.domain.GroupMembershipCodec
import com.onebingwa.app.worker.domain.GroupMemberships
import com.onebingwa.app.worker.domain.GroupSubscription
import com.onebingwa.app.worker.domain.GroupSyncState
import com.onebingwa.app.worker.domain.MembershipKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureWorkerStoreAdapter @Inject constructor(
    private val prefs: SecurePreferencesManager,
) : WorkerCredentialPort {
    private val _memberships = MutableStateFlow(readMemberships())
    private val syncing = ConcurrentHashMap<String, GroupSyncState>()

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
        return _memberships.value.firstOrNull { !it.isConnect() }?.credential?.takeIf { it.isNotBlank() }
            ?: _memberships.value.firstOrNull()?.credential?.takeIf { it.isNotBlank() }
    }

    override fun hasCredential(): Boolean = _memberships.value.any { it.credential.isNotBlank() }

    override fun hasWorkerCredential(): Boolean =
        _memberships.value.any { !it.isConnect() && it.credential.isNotBlank() }

    override fun getNamespace(): String? =
        _memberships.value.firstOrNull { !it.isConnect() }?.namespace
            ?: _memberships.value.firstOrNull()?.namespace

    override fun getClusterName(): String? = joinedNames(_memberships.value)

    override fun observeClusterName(): Flow<String?> =
        _memberships.map { joinedNames(it) }

    override fun save(
        credential: String,
        namespace: String,
        clusterName: String,
        capabilities: List<String>,
        description: String,
        kind: MembershipKind,
        webhookUrl: String,
    ) {
        val current = getMembership(namespace)
        val resolvedDescription = description.trim().ifBlank { current?.description.orEmpty() }
        val membership = current?.copy(
            credential = credential,
            groupName = clusterName,
            description = resolvedDescription,
            kind = kind,
            webhookUrl = webhookUrl.ifBlank { current.webhookUrl },
        )?.withCapabilities(capabilities, created = true)
            ?: GroupSubscription.Companion.create(
                namespace = namespace,
                groupName = clusterName,
                credential = credential,
                description = resolvedDescription,
                capabilities = capabilities,
                kind = kind,
                webhookUrl = webhookUrl,
            )
        upsertMembership(membership)
    }

    override fun upsertMembership(membership: GroupSubscription) {
        val next = _memberships.value
            .filterNot { it.namespace == membership.namespace } + membership
        persist(next)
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
        persist(_memberships.value.filterNot { it.namespace == namespace })
    }

    override fun beginSync(namespace: String): Boolean {
        val current = getSyncState(namespace)
        if (current.inFlight) return false
        syncing[namespace] = current.copy(inFlight = true, lastError = null)
        return true
    }

    override fun endSync(namespace: String, cursor: String?, error: String?) {
        val previous = getSyncState(namespace)
        val now = System.currentTimeMillis()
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
        persist(emptyList())
    }

    private fun persist(memberships: List<GroupSubscription>) {
        prefs.putString(KEY_MEMBERSHIPS, GroupMembershipCodec.encode(memberships))
        val first = memberships.firstOrNull()
        if (first == null) {
            prefs.remove(KEY_CREDENTIAL)
            prefs.remove(KEY_NAMESPACE)
            prefs.remove(KEY_CLUSTER_NAME)
            prefs.remove(KEY_CAPABILITIES)
            // Drop retired single-group prefs keys if present.
            prefs.remove(KEY_LEGACY_CLUSTER_ID)
            prefs.remove(KEY_LEGACY_GROUP_ID)
            prefs.remove(KEY_LEGACY_GROUP_NAME)
        } else {
            prefs.putString(KEY_CREDENTIAL, first.credential)
            prefs.putString(KEY_NAMESPACE, first.namespace)
            prefs.putString(KEY_CLUSTER_NAME, first.groupName)
            prefs.putString(KEY_CAPABILITIES, first.serializedCapabilities().joinToString(","))
            prefs.remove(KEY_LEGACY_CLUSTER_ID)
            prefs.remove(KEY_LEGACY_GROUP_ID)
            prefs.remove(KEY_LEGACY_GROUP_NAME)
        }
        _memberships.value = memberships
    }

    private fun readMemberships(): List<GroupSubscription> {
        val stored = GroupMembershipCodec.decode(prefs.getString(KEY_MEMBERSHIPS))
        if (stored.isNotEmpty()) {
            // Re-encode so local JSON uses namespace going forward.
            prefs.putString(KEY_MEMBERSHIPS, GroupMembershipCodec.encode(stored))
            return stored
        }
        return GroupMembershipCodec.fromLegacyPrefs(
            credential = prefs.getString(KEY_CREDENTIAL),
            namespace = prefs.getString(KEY_NAMESPACE)
                ?: prefs.getString(KEY_LEGACY_CLUSTER_ID)
                ?: prefs.getString(KEY_LEGACY_GROUP_ID),
            clusterName = prefs.getString(KEY_CLUSTER_NAME)
                ?: prefs.getString(KEY_LEGACY_GROUP_NAME),
            capabilitiesCsv = prefs.getString(KEY_CAPABILITIES),
        )
    }

    private fun joinedNames(memberships: List<GroupSubscription>): String? =
        memberships.map { it.groupName.trim() }
            .filter { it.isNotBlank() }
            .takeIf { it.isNotEmpty() }
            ?.joinToString(" · ")

    companion object {
        private const val KEY_MEMBERSHIPS = "worker_group_memberships"
        private const val KEY_CREDENTIAL = "worker_device_credential"
        private const val KEY_NAMESPACE = "worker_namespace"
        private const val KEY_CLUSTER_NAME = "worker_cluster_name"
        private const val KEY_CAPABILITIES = "worker_cluster_capabilities"

        // Retired keys — read once for upgrade, then cleared on persist.
        private const val KEY_LEGACY_CLUSTER_ID = "worker_cluster_id"
        private const val KEY_LEGACY_GROUP_ID = "worker_group_id"
        private const val KEY_LEGACY_GROUP_NAME = "worker_group_name"
    }
}