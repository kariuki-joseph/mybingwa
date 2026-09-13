package com.onebingwa.app.ports.outbound

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import com.onebingwa.app.worker.domain.GroupEnrollment
import com.onebingwa.app.worker.domain.GroupWorkerProfile
import com.onebingwa.app.worker.domain.QrPayload

interface GroupJoinPort {
    suspend fun preview(payload: QrPayload): String

    suspend fun enroll(payload: QrPayload, model: String): GroupEnrollment

    suspend fun downloadGroupOffers(namespace: String): List<Pair<Offer, OfferVerificationInfo>>

    suspend fun downloadGroupProfile(namespace: String): GroupWorkerProfile?

    suspend fun leaveGroup(namespace: String)
}
