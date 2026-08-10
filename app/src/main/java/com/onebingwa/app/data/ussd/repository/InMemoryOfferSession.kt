package com.onebingwa.app.data.ussd.repository

import com.onebingwa.app.offers.domain.model.VerifiedOfferStep
import com.onebingwa.app.domain.ussd.enums.OfferStepState
import com.onebingwa.app.domain.ussd.repository.OfferSession
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryOfferSession @Inject constructor() : OfferSession {

    private var steps: MutableList<VerifiedOfferStep> = mutableListOf()
    private var pointer = 0
    private var paginationCount = 0
    private var substitutionCount = 0
    private var stepState = OfferStepState.IDLE
    private var dryRunArmed = false
    private var dryRunActive = false
    private var armedDryRunSteps: List<VerifiedOfferStep> = emptyList()

    override fun currentStepState(): OfferStepState = stepState

    override fun setCurrentStepState(state: OfferStepState) {
        stepState = state
    }

    override fun armDryRun(steps: List<VerifiedOfferStep>) {
        dryRunArmed = true
        armedDryRunSteps = if (steps.size <= 1) emptyList() else steps.dropLast(1)
    }

    override fun isDryRun(): Boolean = dryRunActive

    override fun start(steps: List<VerifiedOfferStep>) {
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
        resetStepState()
    }

    override fun currentStep(): VerifiedOfferStep? {
        return steps.getOrNull(pointer)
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

    override fun substituteCurrentStep(step: VerifiedOfferStep, maxSubstitutions: Int): Boolean {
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
