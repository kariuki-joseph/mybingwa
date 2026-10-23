package com.onebingwa.app.worker.domain

class GroupSubscription private constructor(
    val namespace: String,
    val groupName: String,
    val credential: String,
    val description: String,
    private val capabilities: Capabilities,
    val offerIds: Set<String>,
    val lastSyncCursor: String?,
    val lastSyncedAt: Long?,
    val kind: MembershipKind,
    val webhookUrl: String,
    val routingAmounts: List<Int>,
    val offerSellPrices: List<OfferSellPrice>,
) {
    fun isConnect(): Boolean = kind == MembershipKind.CONNECT || namespace == CONNECT_NAMESPACE

    fun copy(
        namespace: String = this.namespace,
        groupName: String = this.groupName,
        credential: String = this.credential,
        description: String = this.description,
        offerIds: Set<String> = this.offerIds,
        lastSyncCursor: String? = this.lastSyncCursor,
        lastSyncedAt: Long? = this.lastSyncedAt,
        kind: MembershipKind = this.kind,
        webhookUrl: String = this.webhookUrl,
        routingAmounts: List<Int> = this.routingAmounts,
        offerSellPrices: List<OfferSellPrice> = this.offerSellPrices,
    ): GroupSubscription = GroupSubscription(
        namespace = namespace,
        groupName = groupName,
        credential = credential,
        description = description,
        capabilities = capabilities,
        offerIds = offerIds,
        lastSyncCursor = lastSyncCursor,
        lastSyncedAt = lastSyncedAt,
        kind = kind,
        webhookUrl = webhookUrl,
        routingAmounts = routingAmounts,
        offerSellPrices = offerSellPrices,
    )

    fun reviseFromProfile(
        groupName: String,
        description: String,
        capabilityTokens: List<String>,
        routingAmounts: List<Int> = this.routingAmounts,
        offerSellPrices: List<OfferSellPrice> = this.offerSellPrices,
    ): GroupSubscription = GroupSubscription(
        namespace = namespace,
        groupName = groupName,
        credential = credential,
        description = description,
        capabilities = if (capabilityTokens.isEmpty()) {
            capabilities
        } else {
            Capabilities.reconstitute(capabilityTokens)
        },
        offerIds = offerIds,
        lastSyncCursor = lastSyncCursor,
        lastSyncedAt = lastSyncedAt,
        kind = kind,
        webhookUrl = webhookUrl,
        routingAmounts = routingAmounts,
        offerSellPrices = offerSellPrices,
    )

    internal fun withCapabilities(tokens: List<String>, created: Boolean): GroupSubscription =
        GroupSubscription(
            namespace = namespace,
            groupName = groupName,
            credential = credential,
            description = description,
            capabilities = if (created) Capabilities.create(tokens) else Capabilities.reconstitute(tokens),
            offerIds = offerIds,
            lastSyncCursor = lastSyncCursor,
            lastSyncedAt = lastSyncedAt,
            kind = kind,
            webhookUrl = webhookUrl,
            routingAmounts = routingAmounts,
            offerSellPrices = offerSellPrices,
        )

    fun allowsUssdDial(): Boolean = !isConnect() && capabilities.includesRunUssd()

    fun allowsSmsSend(): Boolean = !isConnect() && capabilities.includesSendMessages()

    internal fun serializedCapabilities(): List<String> = capabilities.serializedTokens()

    /** Inherited cluster tokens this device can actually perform on this node. */
    fun effectiveCapabilities(
        canRunUssd: Boolean,
        canSendMessages: Boolean,
    ): List<String> {
        if (isConnect()) return emptyList()
        return serializedCapabilities().filter { token ->
            when (token) {
                ClusterCapability.RUN_USSD -> canRunUssd
                ClusterCapability.SEND_MESSAGES -> canSendMessages
                else -> false
            }
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GroupSubscription) return false
        return namespace == other.namespace &&
            groupName == other.groupName &&
            credential == other.credential &&
            description == other.description &&
            capabilities.serializedTokens() == other.capabilities.serializedTokens() &&
            offerIds == other.offerIds &&
            lastSyncCursor == other.lastSyncCursor &&
            lastSyncedAt == other.lastSyncedAt &&
            kind == other.kind &&
            webhookUrl == other.webhookUrl &&
            routingAmounts == other.routingAmounts &&
            offerSellPrices == other.offerSellPrices
    }

    override fun hashCode(): Int {
        var result = namespace.hashCode()
        result = 31 * result + groupName.hashCode()
        result = 31 * result + credential.hashCode()
        result = 31 * result + description.hashCode()
        result = 31 * result + capabilities.serializedTokens().hashCode()
        result = 31 * result + offerIds.hashCode()
        result = 31 * result + (lastSyncCursor?.hashCode() ?: 0)
        result = 31 * result + (lastSyncedAt?.hashCode() ?: 0)
        result = 31 * result + kind.hashCode()
        result = 31 * result + webhookUrl.hashCode()
        result = 31 * result + routingAmounts.hashCode()
        result = 31 * result + offerSellPrices.hashCode()
        return result
    }

    companion object {
        fun create(
            namespace: String,
            groupName: String,
            credential: String,
            description: String = "",
            capabilities: List<String> = emptyList(),
            offerIds: Set<String> = emptySet(),
            lastSyncCursor: String? = null,
            lastSyncedAt: Long? = null,
            kind: MembershipKind = MembershipKind.WORKER,
            webhookUrl: String = "",
            routingAmounts: List<Int> = emptyList(),
            offerSellPrices: List<OfferSellPrice> = emptyList(),
        ): GroupSubscription {
            val ns = namespace.trim()
            val cred = credential.trim()
            require(ns.isNotEmpty()) { "Group membership requires a namespace" }
            require(cred.isNotEmpty()) { "Group membership requires a credential" }
            return GroupSubscription(
                namespace = ns,
                groupName = groupName.trim(),
                credential = cred,
                description = description.trim(),
                capabilities = Capabilities.create(capabilities),
                offerIds = offerIds,
                lastSyncCursor = lastSyncCursor,
                lastSyncedAt = lastSyncedAt,
                kind = kind,
                webhookUrl = webhookUrl.trim(),
                routingAmounts = routingAmounts,
                offerSellPrices = offerSellPrices,
            )
        }

        fun reconstitute(
            namespace: String,
            groupName: String = "",
            credential: String = "",
            description: String = "",
            capabilities: List<String> = emptyList(),
            offerIds: Set<String> = emptySet(),
            lastSyncCursor: String? = null,
            lastSyncedAt: Long? = null,
            kind: MembershipKind = MembershipKind.WORKER,
            webhookUrl: String = "",
            routingAmounts: List<Int> = emptyList(),
            offerSellPrices: List<OfferSellPrice> = emptyList(),
        ): GroupSubscription = GroupSubscription(
            namespace = namespace,
            groupName = groupName,
            credential = credential,
            description = description,
            capabilities = Capabilities.reconstitute(capabilities),
            offerIds = offerIds,
            lastSyncCursor = lastSyncCursor,
            lastSyncedAt = lastSyncedAt,
            kind = kind,
            webhookUrl = webhookUrl,
            routingAmounts = routingAmounts,
            offerSellPrices = offerSellPrices,
        )
    }
}

data class GroupSyncState(
    val inFlight: Boolean = false,
    val lastSyncCursor: String? = null,
    val lastSyncedAt: Long? = null,
    val lastError: String? = null,
)
