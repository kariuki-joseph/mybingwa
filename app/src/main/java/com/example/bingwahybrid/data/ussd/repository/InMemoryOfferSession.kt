package com.example.bingwahybrid.data.ussd.repository

import com.example.bingwahybrid.domain.offers.model.VerifiedOfferStep
import com.example.bingwahybrid.domain.portal.getOrNull
import com.example.bingwahybrid.domain.ussd.repository.OfferSession
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryOfferSession @Inject constructor() : OfferSession {

    private var steps: List<VerifiedOfferStep> = emptyList()
    private var pointer = 0
    private var paginationCount = 0

    override fun start(steps: List<VerifiedOfferStep>) {
        this.steps = steps
        pointer = 0
        paginationCount = 0
    }

    override fun currentStep(): VerifiedOfferStep? {
        return steps.getOrNull(pointer)
    }

    override fun moveToNextStep() {
        pointer++
        resetPagination()
    }

    override fun incrementPagination() {
        paginationCount++
    }

    override fun resetPagination() {
        paginationCount = 0
    }

    override fun currentPagination(): Int {
        return paginationCount
    }

    override fun isComplete(): Boolean {
        return pointer >= steps.size
    }

    override fun isActive(): Boolean {
        return steps.isNotEmpty() && !isComplete()
    }

    override fun clear() {
        steps = emptyList()
        pointer = 0
        paginationCount = 0
    }
}