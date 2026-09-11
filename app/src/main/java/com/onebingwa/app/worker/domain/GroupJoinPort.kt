package com.onebingwa.app.worker.domain

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo

interface GroupJoinPort {
    suspend fun preview(payload: QrPayload): String

    suspend fun enroll(payload: QrPayload, model: String): GroupEnrollment

    suspend fun downloadGroupOffers(groupId: String): List<Pair<Offer, OfferVerificationInfo>>

    suspend fun downloadGroupProfile(groupId: String): GroupWorkerProfile?

    suspend fun leaveGroup(groupId: String)
}

data class GroupSummary(
    val groupId: String,
    val name: String,
    val description: String = "",
)

data class GroupWorkerProfile(
    val groupId: String,
    val groupName: String,
    val description: String = "",
    val capabilities: List<String>,
    val groups: List<GroupSummary> = emptyList(),
)
