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
    @SerializedName(value = "namespace", alternate = ["group_id", "groupId"])
    val namespace: String = "",
    val name: String? = null,
    val description: String? = null,
)

@KeepApiModel
data class WorkerProfileDto(
    @SerializedName("cluster_id")
    val clusterId: String = "",
    @SerializedName(value = "namespace", alternate = ["group_id", "groupId"])
    val namespace: String = "",
    @SerializedName("cluster_name")
    val clusterName: String = "",
    val description: String? = null,
    val groups: List<WorkerGroupSummaryDto> = emptyList(),
    val capabilities: List<String> = emptyList(),
)

@KeepApiModel
data class GroupEnrollmentDto(
    @SerializedName("cluster_id")
    val clusterId: String = "",
    @SerializedName(value = "namespace", alternate = ["group_id", "groupId"])
    val namespace: String = "",
    @SerializedName("cluster_name")
    val clusterName: String = "",
    val description: String? = null,
    val capabilities: List<String> = emptyList(),
    @SerializedName("device_id")
    val deviceId: String = "",
    @SerializedName("device_name")
    val deviceName: String = "",
    val credential: String = "",
)

fun GroupEnrollmentDto.toDomain() = GroupEnrollment(
    clusterId = namespace.takeIf { it.isNotBlank() } ?: clusterId,
    clusterName = clusterName,
    description = description.orEmpty(),
    capabilities = capabilities,
    deviceId = deviceId,
    deviceName = deviceName,
    credential = credential,
)

fun WorkerProfileDto.toWorkerProfile(requestedGroupId: String): GroupWorkerProfile {
    val resolvedId = namespace.takeIf { it.isNotBlank() }
        ?: clusterId.takeIf { it.isNotBlank() }
        ?: requestedGroupId
    val summaries = groups.map { summary ->
        GroupSummary(
            groupId = summary.namespace,
            name = summary.name.orEmpty(),
            description = summary.description.orEmpty(),
        )
    }
    val matched = summaries.firstOrNull { it.groupId == resolvedId }
        ?: summaries.firstOrNull { it.groupId == requestedGroupId }
    return GroupWorkerProfile(
        groupId = resolvedId,
        groupName = matched?.name?.takeIf { it.isNotBlank() } ?: clusterName,
        description = matched?.description?.takeIf { it.isNotBlank() }
            ?: description.orEmpty(),
        capabilities = capabilities,
        groups = summaries,
    )
}
