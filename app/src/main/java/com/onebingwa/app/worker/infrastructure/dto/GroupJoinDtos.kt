package com.onebingwa.app.worker.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.worker.domain.GroupEnrollment
import com.onebingwa.app.worker.domain.GroupSummary
import com.onebingwa.app.worker.domain.GroupWorkerProfile

@KeepApiModel
data class GroupEnrollmentPreviewDto(
    @SerializedName("cluster_name")
    val clusterName: String,
)

@KeepApiModel
data class EnrollGroupDeviceRequest(
    val token: String,
    val model: String,
    @SerializedName("device_key")
    val deviceKey: String? = null,
)

@KeepApiModel
data class WorkerGroupSummaryDto(
    val namespace: String = "",
    val name: String? = null,
    val description: String? = null,
)

@KeepApiModel
data class WorkerProfileDto(
    val namespace: String = "",
    @SerializedName("cluster_name")
    val clusterName: String = "",
    val description: String? = null,
    val groups: List<WorkerGroupSummaryDto> = emptyList(),
    val capabilities: List<String> = emptyList(),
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
    )
}

fun WorkerProfileDto.toWorkerProfile(requestedNamespace: String): GroupWorkerProfile {
    val resolved = namespace.takeIf { it.isNotBlank() } ?: requestedNamespace
    val summaries = groups.map { summary ->
        GroupSummary(
            namespace = summary.namespace,
            name = summary.name.orEmpty(),
            description = summary.description.orEmpty(),
        )
    }
    val matched = summaries.firstOrNull { it.namespace == resolved }
        ?: summaries.firstOrNull { it.namespace == requestedNamespace }
    return GroupWorkerProfile(
        namespace = resolved,
        groupName = matched?.name?.takeIf { it.isNotBlank() } ?: clusterName,
        description = matched?.description?.takeIf { it.isNotBlank() }
            ?: description.orEmpty(),
        capabilities = capabilities,
        groups = summaries,
    )
}
