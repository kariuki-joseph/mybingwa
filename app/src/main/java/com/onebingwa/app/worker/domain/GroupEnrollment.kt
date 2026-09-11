package com.onebingwa.app.worker.domain

data class GroupEnrollment(
    val clusterId: String,
    val clusterName: String,
    val description: String = "",
    val capabilities: List<String>,
    val deviceId: String,
    val deviceName: String,
    val credential: String,
) {
    val groupId: String get() = clusterId
}
