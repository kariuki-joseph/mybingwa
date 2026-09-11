package com.onebingwa.app.worker.domain

data class GroupSubscription(
    val groupId: String,
    val groupName: String,
    val credential: String,
    val description: String = "",
    val capabilities: List<String> = emptyList(),
    val offerIds: Set<String> = emptySet(),
    val lastSyncCursor: String? = null,
    val lastSyncedAt: Long? = null,
)

data class GroupSyncState(
    val inFlight: Boolean = false,
    val lastSyncCursor: String? = null,
    val lastSyncedAt: Long? = null,
    val lastError: String? = null,
)