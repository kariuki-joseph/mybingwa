package com.onebingwa.app.worker.domain

data class GroupSummary(
    val namespace: String,
    val name: String,
    val description: String = "",
)

data class GroupWorkerProfile(
    val namespace: String,
    val groupName: String,
    val description: String = "",
    val capabilities: List<String>,
    val groups: List<GroupSummary> = emptyList(),
)
