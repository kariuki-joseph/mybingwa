package com.onebingwa.app.worker.domain

class GroupEnrollment private constructor(
    val namespace: String,
    val clusterName: String,
    val description: String,
    private val capabilities: Capabilities,
    /** devices.id (UUID). */
    val deviceId: String,
    /** Memorable device slug (e.g. otter-7k). */
    val slug: String,
    val deviceName: String,
    val credential: String,
    val offerIds: List<String>,
    val kind: MembershipKind,
    val webhookUrl: String,
) {
    fun isConnect(): Boolean = kind == MembershipKind.CONNECT

    fun canDownloadOffers(): Boolean = !isConnect() && capabilities.includesRunUssd()

    fun requiresUssdDial(): Boolean = capabilities.includesRunUssd()

    internal fun serializedCapabilities(): List<String> = capabilities.serializedTokens()

    fun copy(
        namespace: String = this.namespace,
        clusterName: String = this.clusterName,
        description: String = this.description,
        deviceId: String = this.deviceId,
        slug: String = this.slug,
        deviceName: String = this.deviceName,
        credential: String = this.credential,
        offerIds: List<String> = this.offerIds,
        kind: MembershipKind = this.kind,
        webhookUrl: String = this.webhookUrl,
    ): GroupEnrollment = GroupEnrollment(
        namespace = namespace,
        clusterName = clusterName,
        description = description,
        capabilities = capabilities,
        deviceId = deviceId,
        slug = slug,
        deviceName = deviceName,
        credential = credential,
        offerIds = offerIds,
        kind = kind,
        webhookUrl = webhookUrl,
    )

    companion object {
        fun create(
            namespace: String,
            clusterName: String,
            description: String = "",
            capabilities: List<String>,
            deviceId: String,
            slug: String,
            deviceName: String,
            credential: String,
            offerIds: List<String> = emptyList(),
            kind: MembershipKind = MembershipKind.WORKER,
            webhookUrl: String = "",
        ): GroupEnrollment {
            val ns = namespace.trim()
            val cred = credential.trim()
            require(ns.isNotEmpty()) { "Group enrollment requires a namespace" }
            require(cred.isNotEmpty()) { "Group enrollment requires a credential" }
            return GroupEnrollment(
                namespace = ns,
                clusterName = clusterName.trim(),
                description = description.trim(),
                capabilities = Capabilities.create(capabilities),
                deviceId = deviceId.trim(),
                slug = slug.trim(),
                deviceName = deviceName,
                credential = cred,
                offerIds = offerIds,
                kind = kind,
                webhookUrl = webhookUrl.trim(),
            )
        }

        fun reconstitute(
            namespace: String,
            clusterName: String,
            description: String = "",
            capabilities: List<String>,
            deviceId: String,
            slug: String,
            deviceName: String,
            credential: String,
            offerIds: List<String> = emptyList(),
            kind: MembershipKind = MembershipKind.WORKER,
            webhookUrl: String = "",
        ): GroupEnrollment = GroupEnrollment(
            namespace = namespace,
            clusterName = clusterName,
            description = description,
            capabilities = Capabilities.reconstitute(capabilities),
            deviceId = deviceId,
            slug = slug,
            deviceName = deviceName,
            credential = credential,
            offerIds = offerIds,
            kind = kind,
            webhookUrl = webhookUrl,
        )
    }
}
