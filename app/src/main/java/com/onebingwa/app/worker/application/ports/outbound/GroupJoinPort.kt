package com.onebingwa.app.worker.application.ports.outbound

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.worker.domain.GroupEnrollment
import com.onebingwa.app.worker.domain.GroupWorkerProfile
import com.onebingwa.app.worker.domain.QrPayload

interface GroupJoinPort {
    suspend fun preview(payload: QrPayload): String

    suspend fun enroll(payload: QrPayload, model: String): GroupEnrollment

    suspend fun downloadGroupOffers(offersHref: String, clusterId: String): List<Offer>

    suspend fun downloadGroupProfile(namespace: String): GroupWorkerProfile?

    suspend fun leaveGroup(namespace: String)
}
