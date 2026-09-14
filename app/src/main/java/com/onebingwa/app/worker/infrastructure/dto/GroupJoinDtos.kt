package com.onebingwa.app.worker.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.worker.domain.CONNECT_NAMESPACE
import com.onebingwa.app.offers.infrastructure.response.ApiOfferStep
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
)

@KeepApiModel
data class ConnectIngestRequest(
    val message: String,
)

@KeepApiModel
data class ConnectIngestResponse(
    @SerializedName("event_id")
    val eventId: String? = null,
    val event: String? = null,
    val status: String? = null,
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
data class WorkerGroupOfferItemDto(
    val id: String = "",
    @SerializedName("ussd_code")
    val ussdCode: String = "",
    val steps: List<ApiOfferStep> = emptyList(),
)

@KeepApiModel
data class WorkerGroupOffersLinksDto(
    val self: HalHrefDto? = null,
)

@KeepApiModel
data class WorkerGroupOffersDto(
    val offers: List<WorkerGroupOfferItemDto> = emptyList(),
    @SerializedName("_links")
    val links: WorkerGroupOffersLinksDto? = null,
)

@KeepApiModel
data class WorkerMeDto(
    @SerializedName("device_id")
    val deviceId: String = "",
    val name: String = "",
    val groups: List<WorkerMeGroupDto> = emptyList(),
)

@KeepApiModel
data class GroupEnrollmentDeviceDto(
    val id: String = "",
    val name: String = "",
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

fun ConnectEnrollmentDto.toDomain(): GroupEnrollment =
    GroupEnrollment.create(
        namespace = CONNECT_NAMESPACE,
        clusterName = businessName,
        description = "",
        capabilities = emptyList(),
        deviceId = CONNECT_NAMESPACE,
        deviceName = businessName,
        credential = credential,
        kind = MembershipKind.CONNECT,
        webhookUrl = webhookUrl,
    )

fun GroupEnrollmentDto.toDomain(): GroupEnrollment {
    val enrolled = device ?: GroupEnrollmentDeviceDto()
    return GroupEnrollment.create(
        namespace = namespace,
        clusterName = clusterName,
        description = description.orEmpty(),
        capabilities = capabilities,
        deviceId = enrolled.id,
        deviceName = enrolled.name,
        credential = enrolled.credential,
        offerIds = offerIds,
        kind = MembershipKind.WORKER,
    )
}

fun WorkerMeDto.toWorkerProfile(): GroupWorkerProfile =
    GroupWorkerProfile(
        deviceId = deviceId,
        name = name,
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
