package com.example.bingwahybrid.domain.ussd.repository

import com.example.bingwahybrid.domain.offers.model.VerifiedOfferStep

interface OfferSession {
    fun start(steps: List<VerifiedOfferStep>)
    fun currentStep(): VerifiedOfferStep?
    fun moveToNextStep()
    fun incrementPagination()
    fun resetPagination()
    fun currentPagination(): Int
    fun isComplete(): Boolean
    fun isActive(): Boolean
    fun clear()
}