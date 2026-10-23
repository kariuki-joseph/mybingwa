package com.onebingwa.app.worker.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.proguard.KeepApiModel

/** Claim payload — addressed by commandId + fencingToken only (no payment/txn/job ids). */
@KeepApiModel
data class AssignedJobDto(
    @SerializedName(value = "command_id", alternate = ["commandId"])
    val commandId: String = "",
    @SerializedName(value = "fencing_token", alternate = ["fencingToken"])
    val fencingToken: Long = 0,
    @SerializedName(value = "lease_ttl_seconds", alternate = ["leaseTtlSeconds"])
    val leaseTtlSeconds: Int = 40,
    @SerializedName(value = "job_timeout_seconds", alternate = ["jobTimeoutSeconds"])
    val jobTimeoutSeconds: Int = 40,
    val job: AssignedJobSpecDto = AssignedJobSpecDto(),
)

@KeepApiModel
data class AssignedJobSpecDto(
    val type: String = "ussd_offer",
    @SerializedName(value = "offer_code", alternate = ["offerCode"])
    val offerCode: String? = null,
    @SerializedName(value = "ussd_code", alternate = ["ussdCode"])
    val ussdCode: String? = null,
    val amount: Int? = null,
    val recipient: String? = null,
    @SerializedName(value = "cluster_id", alternate = ["clusterId"])
    val clusterId: String? = null,
    /** Snapshot of steps+tags frozen at grant. Always arrays on the wire. */
    @SerializedName(value = "ussd_steps", alternate = ["ussdSteps"])
    val ussdSteps: List<ClaimedUssdStepDto> = emptyList(),
)

@KeepApiModel
data class ClaimedUssdStepDto(
    val type: String = "SELECT",
    val pattern: String? = null,
    @SerializedName(value = "input_mode", alternate = ["inputMode"])
    val inputMode: String? = null,
    @SerializedName(value = "input_value", alternate = ["inputValue"])
    val inputValue: String? = null,
    @SerializedName(value = "input_key", alternate = ["inputKey"])
    val inputKey: String? = null,
    val tags: List<String> = emptyList(),
)

@KeepApiModel
data class RenewLeaseRequest(
    @SerializedName("fencing_token")
    val fencingToken: Long,
)

@KeepApiModel
data class RenewLeaseResponse(
    @SerializedName(value = "command_id", alternate = ["commandId"])
    val commandId: String? = null,
    @SerializedName(value = "fencing_token", alternate = ["fencingToken"])
    val fencingToken: Long? = null,
    @SerializedName(value = "lease_ttl_seconds", alternate = ["leaseTtlSeconds"])
    val leaseTtlSeconds: Int? = null,
    @SerializedName(value = "expires_at", alternate = ["expiresAt"])
    val expiresAt: String? = null,
)

@KeepApiModel
data class CommandUssdEventDto(
    val sequence: Long,
    @SerializedName("event_type")
    val eventType: String,
    val payload: Map<String, Any?>,
    val timestamp: String? = null,
)

@KeepApiModel
data class CommandUssdResponsesRequest(
    @SerializedName("fencing_token")
    val fencingToken: Long,
    val events: List<CommandUssdEventDto>,
)

@KeepApiModel
data class CommandResultRequest(
    @SerializedName("fencing_token")
    val fencingToken: Long,
    val sequence: Long,
    val status: String,
    val payload: Map<String, Any?>? = null,
)

@KeepApiModel
data class CommandLateReportRequest(
    @SerializedName("fencing_token")
    val fencingToken: Long,
    val events: List<CommandUssdEventDto>,
)
