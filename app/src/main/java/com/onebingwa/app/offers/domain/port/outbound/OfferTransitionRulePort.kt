package com.onebingwa.app.offers.domain.port.outbound

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.offers.domain.model.OfferTransitionRule
import java.util.UUID

interface OfferTransitionRulePort {
    suspend fun addRule(rule: OfferTransitionRule)
    suspend fun updateRule(rule: OfferTransitionRule)
    suspend fun deleteRule(ruleId: UUID)
    suspend fun getRuleById(ruleId: UUID): OfferTransitionRule?
    suspend fun getNextRules(
        sourceOfferId: UUID,
        status: TransactionStatus,
        namespace: String? = null,
    ): List<OfferTransitionRule>

    suspend fun getRulesForOffer(offerId: UUID, namespace: String? = null): List<OfferTransitionRule>
}