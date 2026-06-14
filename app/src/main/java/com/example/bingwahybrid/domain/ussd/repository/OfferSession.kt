package com.example.bingwahybrid.domain.ussd.repository

import com.example.bingwahybrid.domain.offers.model.VerifiedOfferStep
import com.example.bingwahybrid.domain.ussd.enums.OfferStepState

interface OfferSession {
    fun start(steps: List<VerifiedOfferStep>)
    fun currentStep(): VerifiedOfferStep?
    fun currentStepState(): OfferStepState
    fun setCurrentStepState(state: OfferStepState)
    fun moveToNextStep()
    fun incrementPagination()
    fun resetPagination()
    fun currentPagination(): Int
    fun isComplete(): Boolean
    fun isActive(): Boolean
    fun substituteCurrentStep(step: VerifiedOfferStep, maxSubstitutions: Int = 1): Boolean
    fun substitutionCount(): Int
    fun clear()
}
