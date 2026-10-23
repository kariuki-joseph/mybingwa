package com.onebingwa.app.transactions.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.proguard.KeepApiModel

@KeepApiModel
data class UpdateTransactionResultDto(
    val status: String,
    val response: TransactionResponseBodyDto? = null,
    @SerializedName("command_id")
    val commandId: String? = null,
    @SerializedName("device_id")
    val deviceId: String? = null,
    @SerializedName("cluster_id")
    val clusterId: String? = null,
    @SerializedName("fencing_token")
    val fencingToken: Long,
    @SerializedName("node_attempts")
    val nodeAttempts: Int? = null,
)

@KeepApiModel
data class TransactionResponseBodyDto(
    val message: String,
    val kind: String = "final",
)

@KeepApiModel
data class UpdateTransactionUssdDto(
    val message: String,
    @SerializedName("fencing_token")
    val fencingToken: Long,
    @SerializedName("command_id")
    val commandId: String? = null,
    @SerializedName("device_id")
    val deviceId: String? = null,
    @SerializedName("cluster_id")
    val clusterId: String? = null,
)
