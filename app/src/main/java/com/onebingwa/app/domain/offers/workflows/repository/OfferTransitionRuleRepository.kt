package com.onebingwa.app.domain.offers.workflows.repository

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.offers.workflows.model.OfferTransitionRule
import java.util.UUID

interface OfferTransitionRuleRepository {
    suspend fun addRule(rule: OfferTransitionRule)
    suspend fun updateRule(rule: OfferTransitionRule)
    suspend fun deleteRule(ruleId: UUID)
    suspend fun getRuleById(ruleId: UUID): OfferTransitionRule?
    suspend fun getNextRules(
        sourceOfferId: UUID,
        status: TransactionStatus
    ): List<OfferTransitionRule>

    suspend fun getRulesForOffer(offerId: UUID): List<OfferTransitionRule>
}