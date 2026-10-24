package com.onebingwa.app.transactions.ussd.infrastructure.repository

import com.onebingwa.app.offers.domain.model.OfferStep
import com.onebingwa.app.transactions.ussd.domain.enums.OfferStepState
import com.onebingwa.app.transactions.ussd.domain.repository.OfferSession
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryOfferSession @Inject constructor() : OfferSession {

    private var steps: MutableList<OfferStep> = mutableListOf()
    private var pointer = 0
    private var paginationCount = 0
    private var substitutionCount = 0
    private var stepState = OfferStepState.IDLE
    private var dryRunArmed = false
    private var dryRunActive = false
    private var armedDryRunSteps: List<OfferStep> = emptyList()
    private var checkoutReached = false

    override fun currentStepState(): OfferStepState = stepState

    override fun setCurrentStepState(state: OfferStepState) {
        stepState = state
    }

    override fun armDryRun(steps: List<OfferStep>) {
        dryRunArmed = true
        armedDryRunSteps = if (steps.size <= 1) emptyList() else steps.dropLast(1)
    }

    override fun isDryRun(): Boolean = dryRunActive

    override fun stepsToEnter(fallback: List<OfferStep>): List<OfferStep> {
        if (!dryRunArmed) return fallback
        return armedDryRunSteps.ifEmpty {
            if (fallback.size <= 1) emptyList() else fallback.dropLast(1)
        }
    }

    override fun start(steps: List<OfferStep>) {
        val effectiveSteps = if (dryRunArmed) {
            dryRunArmed = false
            dryRunActive = true
            val armed = armedDryRunSteps
            armedDryRunSteps = emptyList()
            armed.ifEmpty {
                if (steps.size <= 1) emptyList() else steps.dropLast(1)
            }
        } else {
            dryRunActive = false
            steps
        }
        this.steps = effectiveSteps.toMutableList()
        pointer = 0
        paginationCount = 0
        checkoutReached = false
        resetStepState()
    }

    override fun currentStep(): OfferStep? {
        return steps.getOrNull(pointer)
    }

    override fun peekNextStep(): OfferStep? {
        return steps.getOrNull(pointer + 1)
    }

    override fun moveToNextStep() {
        pointer++
        resetPagination()
        resetStepState()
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

    override fun hasReachedCheckout(): Boolean {
        if (checkoutReached) return true
        if (steps.isEmpty()) return false
        val lastVisited = minOf(pointer, steps.lastIndex)
        return (0..lastVisited).any { steps[it].requiresCheckoutGate() }
    }

    override fun markCheckoutReached() {
        checkoutReached = true
    }

    override fun substituteCurrentStep(step: OfferStep, maxSubstitutions: Int): Boolean {
        if (substitutionCount >= maxSubstitutions || pointer >= steps.size) {
            return false
        }
        steps[pointer] = step
        substitutionCount++
        return true
    }

    override fun substitutionCount(): Int = substitutionCount

    override fun clear() {
        steps = mutableListOf()
        pointer = 0
        paginationCount = 0
        checkoutReached = false
        dryRunArmed = false
        dryRunActive = false
        armedDryRunSteps = emptyList()
        resetStepState()
    }

    private fun resetStepState() {
        substitutionCount = 0
        stepState = OfferStepState.IDLE
    }
}
