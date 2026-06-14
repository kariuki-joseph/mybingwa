package com.example.bingwahybrid.data.ussd.repository

import com.example.bingwahybrid.domain.offers.model.VerifiedOfferStep
import com.example.bingwahybrid.domain.portal.getOrNull
import com.example.bingwahybrid.domain.ussd.enums.OfferStepState
import com.example.bingwahybrid.domain.ussd.repository.OfferSession
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryOfferSession @Inject constructor() : OfferSession {

    private var steps: MutableList<VerifiedOfferStep> = mutableListOf()
    private var pointer = 0
    private var paginationCount = 0
    private var substitutionCount = 0

    private var stepState = OfferStepState.IDLE

    override fun currentStepState(): OfferStepState = stepState

    override fun setCurrentStepState(state: OfferStepState) {
        stepState = state
    }

    override fun start(steps: List<VerifiedOfferStep>) {
        this.steps = steps.toMutableList()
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
        resetStepState()
    }

    private fun resetStepState() {
        substitutionCount = 0
        stepState = OfferStepState.IDLE
    }
}
