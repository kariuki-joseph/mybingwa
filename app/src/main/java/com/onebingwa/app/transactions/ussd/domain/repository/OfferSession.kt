package com.onebingwa.app.transactions.ussd.domain.repository

import com.onebingwa.app.offers.domain.model.OfferStep
import com.onebingwa.app.transactions.ussd.domain.enums.OfferStepState

interface OfferSession {
    /**
     * Steps the next [start] will walk, including a dry-run arm with its last step dropped.
     * Does not consume that arm.
     */
    fun stepsToEnter(fallback: List<OfferStep>): List<OfferStep>

    fun start(steps: List<OfferStep>)

    /**
     * Arm a dry-run using the given verification steps in memory.
     * The next [start] consumes these steps with the last one dropped.
     */
    fun armDryRun(steps: List<OfferStep>)

    fun isDryRun(): Boolean

    fun currentStep(): OfferStep?
    /** Next step after [currentStep], or null if none / inactive. Does not advance the pointer. */
    fun peekNextStep(): OfferStep?
    fun currentStepState(): OfferStepState
    fun setCurrentStepState(state: OfferStepState)
    fun moveToNextStep()
    fun incrementPagination()
    fun resetPagination()
    fun currentPagination(): Int
    fun isComplete(): Boolean
    fun isActive(): Boolean

    fun hasReachedCheckout(): Boolean
    fun markCheckoutReached()

    fun substituteCurrentStep(step: OfferStep, maxSubstitutions: Int = 1): Boolean
    fun substitutionCount(): Int
    fun clear()
}
