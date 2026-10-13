package com.onebingwa.app.worker.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.proguard.KeepApiModel
import com.onebingwa.app.worker.domain.CONNECT_NAMESPACE
import com.onebingwa.app.worker.domain.GroupEnrollment
import com.onebingwa.app.worker.domain.GroupSummary
import com.onebingwa.app.worker.domain.GroupWorkerProfile
import com.onebingwa.app.worker.domain.MembershipKind

@KeepApiModel
data class EnrollmentPreviewDto(
    @SerializedName(value = "cluster_name", alternate = ["clusterName"])
    val clusterName: String? = null,
    @SerializedName(value = "businessName", alternate = ["business_name"])
    val businessName: String? = null,
) {
    fun displayName(): String =
        clusterName?.takeIf { it.isNotBlank() }
            ?: businessName?.takeIf { it.isNotBlank() }
            ?: ""
}

@KeepApiModel
data class EnrollGroupDeviceRequest(
    val token: String,
    val model: String,
    @SerializedName("device_key")
    val deviceKey: String? = null,
)

@KeepApiModel
data class EnrollConnectDeviceRequest(
    val token: String,
    val model: String,
)

@KeepApiModel
data class ConnectEnrollmentDto(
    @SerializedName(value = "businessName", alternate = ["business_name"])
    val businessName: String = "",
    @SerializedName(value = "webhookUrl", alternate = ["webhook_url"])
    val webhookUrl: String = "",
    val credential: String = "",
    val device: GroupEnrollmentDeviceDto? = null,
)

@KeepApiModel
data class HalHrefDto(
    val href: String = "",
)

@KeepApiModel
data class WorkerMeGroupLinksDto(
    val offers: HalHrefDto? = null,
)

@KeepApiModel
data class WorkerMeGroupDto(
    val id: String = "",
    val name: String? = null,
    val description: String? = null,
    val capabilities: List<String> = emptyList(),
    @SerializedName("_links")
    val links: WorkerMeGroupLinksDto? = null,
)

@KeepApiModel
data class WorkerGroupOffersLinksDto(
    val self: HalHrefDto? = null,
)

@KeepApiModel
data class ClusterOffers(
    val version: Int = 0,
    val offers: List<ClusterOfferDto> = emptyList(),
    @SerializedName("_links")
    val links: WorkerGroupOffersLinksDto? = null,
)

@KeepApiModel
data class ClusterCapabilitiesDto(
    @SerializedName(value = "cluster_id", alternate = ["clusterId"])
    val clusterId: String = "",
    val version: Int = 0,
    val capabilities: List<String> = emptyList(),
)

@KeepApiModel
data class AssignedWorkDto(
    val id: String = "",
    @SerializedName(value = "fencing_token", alternate = ["fencingToken"])
    val fencingToken: Long = 0,
    @SerializedName(value = "cluster_id", alternate = ["clusterId"])
    val clusterId: String = "",
    @SerializedName(value = "offer_code", alternate = ["offerCode"])
    val offerCode: String = "",
    val amount: Int? = null,
    val phone: String? = null,
    @SerializedName(value = "expires_at", alternate = ["expiresAt"])
    val expiresAt: String = "",
)

@KeepApiModel
data class RenewLeaseRequest(
    @SerializedName("fencing_token")
    val fencingToken: Long,
)

@KeepApiModel
data class WorkerMeDto(
    @SerializedName(value = "slug", alternate = ["device_id", "deviceId"])
    val slug: String = "",
    @SerializedName(value = "display_name", alternate = ["displayName", "name"])
    val displayName: String = "",
    val groups: List<WorkerMeGroupDto> = emptyList(),
)

@KeepApiModel
data class GroupEnrollmentDeviceDto(
    val id: String = "",
    @SerializedName(value = "slug", alternate = ["device_id", "deviceId"])
    val slug: String = "",
    @SerializedName(value = "display_name", alternate = ["displayName", "name"])
    val displayName: String = "",
    val model: String? = null,
    val credential: String = "",
)

@KeepApiModel
data class GroupEnrollmentDto(
    val namespace: String = "",
    @SerializedName("cluster_name")
    val clusterName: String = "",
    val description: String? = null,
    val capabilities: List<String> = emptyList(),
    @SerializedName("offer_ids")
    val offerIds: List<String> = emptyList(),
    val device: GroupEnrollmentDeviceDto? = null,
)

fun ConnectEnrollmentDto.toDomain(): GroupEnrollment {
    val enrolled = device ?: GroupEnrollmentDeviceDto()
    val slug = enrolled.slug.ifBlank {
        error("Connect enrollment requires device.slug")
    }
    val deviceId = enrolled.id.ifBlank {
        error("Connect enrollment requires device.id")
    }
    return GroupEnrollment.create(
        namespace = CONNECT_NAMESPACE,
        clusterName = businessName,
        description = "",
        capabilities = emptyList(),
        deviceId = deviceId,
        slug = slug,
        deviceName = enrolled.displayName.ifBlank { businessName }.ifBlank { slug },
        credential = credential,
        kind = MembershipKind.CONNECT,
        webhookUrl = webhookUrl,
    )
}

fun GroupEnrollmentDto.toDomain(): GroupEnrollment {
    val enrolled = device ?: GroupEnrollmentDeviceDto()
    val slug = enrolled.slug.ifBlank { enrolled.id }
    return GroupEnrollment.create(
        namespace = namespace,
        clusterName = clusterName,
        description = description.orEmpty(),
        capabilities = capabilities,
        deviceId = enrolled.id.ifBlank { slug },
        slug = slug,
        deviceName = enrolled.displayName.ifBlank { slug },
        credential = enrolled.credential,
        offerIds = offerIds,
        kind = MembershipKind.WORKER,
    )
}

fun WorkerMeDto.toWorkerProfile(): GroupWorkerProfile =
    GroupWorkerProfile(
        slug = slug,
        displayName = displayName,
        groups = groups.map { group ->
            GroupSummary(
                namespace = group.id,
                name = group.name.orEmpty(),
                description = group.description.orEmpty(),
                capabilities = group.capabilities,
                offersHref = group.links?.offers?.href.orEmpty().trim(),
            )
        },
    )
