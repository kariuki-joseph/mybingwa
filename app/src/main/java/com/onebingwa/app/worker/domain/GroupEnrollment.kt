package com.onebingwa.app.worker.domain

class GroupEnrollment private constructor(
    val namespace: String,
    val clusterName: String,
    val description: String,
    private val capabilities: Capabilities,
    val deviceId: String,
    val deviceName: String,
    val credential: String,
) {
    fun canDownloadOffers(): Boolean = capabilities.includesRunUssd()

    fun requiresUssdDial(): Boolean = capabilities.includesRunUssd()

    internal fun serializedCapabilities(): List<String> = capabilities.serializedTokens()

    fun copy(
        namespace: String = this.namespace,
        clusterName: String = this.clusterName,
        description: String = this.description,
        deviceId: String = this.deviceId,
        deviceName: String = this.deviceName,
        credential: String = this.credential,
    ): GroupEnrollment = GroupEnrollment(
        namespace = namespace,
        clusterName = clusterName,
        description = description,
        capabilities = capabilities,
        deviceId = deviceId,
        deviceName = deviceName,
        credential = credential,
    )

    companion object {
        fun create(
            namespace: String,
            clusterName: String,
            description: String = "",
            capabilities: List<String>,
            deviceId: String,
            deviceName: String,
            credential: String,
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
                deviceId = deviceId,
                deviceName = deviceName,
                credential = cred,
            )
        }

        fun reconstitute(
            namespace: String,
            clusterName: String,
            description: String = "",
            capabilities: List<String>,
            deviceId: String,
            deviceName: String,
            credential: String,
        ): GroupEnrollment = GroupEnrollment(
            namespace = namespace,
            clusterName = clusterName,
            description = description,
            capabilities = Capabilities.reconstitute(capabilities),
            deviceId = deviceId,
            deviceName = deviceName,
            credential = credential,
        )
    }
}
