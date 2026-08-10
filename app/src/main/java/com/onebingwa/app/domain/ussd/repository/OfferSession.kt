package com.onebingwa.app.domain.ussd.repository

import com.onebingwa.app.offers.domain.model.VerifiedOfferStep
import com.onebingwa.app.domain.ussd.enums.OfferStepState

interface OfferSession {
    fun start(steps: List<VerifiedOfferStep>)

    /**
     * Arm a dry-run using the given verification steps in memory.
     * The next [start] consumes these steps with the last one dropped.
     */
    fun armDryRun(steps: List<VerifiedOfferStep>)

    fun isDryRun(): Boolean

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
