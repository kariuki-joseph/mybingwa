package com.onebingwa.app.worker.domain

data class GroupSummary(
    val namespace: String,
    val name: String,
    val description: String = "",
    val capabilities: List<String> = emptyList(),
    val offersHref: String = "",
)

data class GroupWorkerProfile(
    val slug: String = "",
    val displayName: String = "",
    val groups: List<GroupSummary> = emptyList(),
)
