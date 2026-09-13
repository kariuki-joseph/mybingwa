package com.onebingwa.app.offers.domain.model

import java.util.UUID

class OfferVerificationInfo private constructor(
    val offerId: UUID,
    val code: String,
    val version: Int,
    val maxPagination: Int = 5,
    val steps: List<OfferStep>,
    val namespace: String = "",
) {
    fun copy(
        offerId: UUID = this.offerId,
        code: String = this.code,
        version: Int = this.version,
        maxPagination: Int = this.maxPagination,
        steps: List<OfferStep> = this.steps,
        namespace: String = this.namespace,
    ): OfferVerificationInfo = OfferVerificationInfo(
        offerId = offerId,
        code = code,
        version = version,
        maxPagination = maxPagination,
        steps = steps,
        namespace = namespace,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is OfferVerificationInfo) return false
        return offerId == other.offerId &&
            code == other.code &&
            version == other.version &&
            maxPagination == other.maxPagination &&
            steps == other.steps &&
            namespace == other.namespace
    }

    override fun hashCode(): Int {
        var result = offerId.hashCode()
        result = 31 * result + code.hashCode()
        result = 31 * result + version
        result = 31 * result + maxPagination
        result = 31 * result + steps.hashCode()
        result = 31 * result + namespace.hashCode()
        return result
    }

    companion object {
        fun create(
            offerId: UUID,
            code: String,
            version: Int,
            maxPagination: Int = 5,
            steps: List<OfferStep>,
            namespace: String = "",
        ): OfferVerificationInfo {
            val trimmedCode = code.trim()
            require(trimmedCode.isNotEmpty()) { "Offer verification requires a code" }
            require(version >= 0) { "Offer verification version must be non-negative" }
            require(maxPagination > 0) { "Offer verification maxPagination must be positive" }
            require(steps.isNotEmpty()) { "Offer verification requires at least one step" }
            return OfferVerificationInfo(
                offerId = offerId,
                code = trimmedCode,
                version = version,
                maxPagination = maxPagination,
                steps = steps,
                namespace = namespace.trim(),
            )
        }

        fun reconstitute(
            offerId: UUID,
            code: String,
            version: Int,
            maxPagination: Int = 5,
            steps: List<OfferStep>,
            namespace: String = "",
        ): OfferVerificationInfo = OfferVerificationInfo(
            offerId = offerId,
            code = code,
            version = version,
            maxPagination = maxPagination,
            steps = steps,
            namespace = namespace,
        )
    }
}
