package com.onebingwa.app.worker.domain

class GroupMemberships private constructor(
    private val items: List<GroupSubscription>,
) {
    fun toList(): List<GroupSubscription> = items

    fun isEmpty(): Boolean = items.isEmpty()

    fun requiresUssdDial(): Boolean = items.any { it.allowsUssdDial() }

    fun canRunUssd(): Boolean = items.isEmpty() || requiresUssdDial()

    fun requiresSmsSend(): Boolean = items.any { it.allowsSmsSend() }

    fun canSendMessages(): Boolean = items.isEmpty() || requiresSmsSend()

    fun mayQueryAirtime(): Boolean = requiresUssdDial()

    fun publishedCapabilities(): List<String> =
        items.flatMap { it.serializedCapabilities() }.distinct()

    companion object {
        fun empty(): GroupMemberships = GroupMemberships(emptyList())

        fun create(subscriptions: List<GroupSubscription>): GroupMemberships {
            val namespaces = HashSet<String>()
            subscriptions.forEach { membership ->
                require(membership.namespace.isNotBlank()) { "Group membership requires a namespace" }
                require(membership.credential.isNotBlank()) { "Group membership requires a credential" }
                require(namespaces.add(membership.namespace)) {
                    "Duplicate group namespace: ${membership.namespace}"
                }
            }
            return GroupMemberships(subscriptions)
        }

        fun reconstitute(subscriptions: List<GroupSubscription>): GroupMemberships =
            GroupMemberships(subscriptions)
    }
}
