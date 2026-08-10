package com.onebingwa.app.offers.infrastructure.adapter

import android.database.sqlite.SQLiteConstraintException
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.offers.infrastructure.mapper.toEntity
import com.onebingwa.app.offers.infrastructure.dao.OfferTransitionRuleDao
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.offers.domain.workflows.DuplicateOfferTransitionRuleException
import com.onebingwa.app.offers.domain.model.OfferTransitionRule
import com.onebingwa.app.offers.domain.port.outbound.OfferTransitionRulePort
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfferTransitionRuleAdapter @Inject constructor(
    private val offerTransitionRuleDao: OfferTransitionRuleDao
) : OfferTransitionRulePort {
    override suspend fun addRule(rule: OfferTransitionRule) {
        try {
            offerTransitionRuleDao.insertRule(rule.toEntity())
        } catch (e: SQLiteConstraintException) {
            throw duplicateRuleException()
        } catch (e: Exception) {
            if (e.cause is SQLiteConstraintException) {
                throw duplicateRuleException()
            }
            throw e
        }
    }

    private fun duplicateRuleException(): DuplicateOfferTransitionRuleException =
        DuplicateOfferTransitionRuleException()

    override suspend fun updateRule(rule: OfferTransitionRule) {
        offerTransitionRuleDao.updateRule(rule.toEntity())
    }

    override suspend fun getRuleById(ruleId: UUID): OfferTransitionRule? {
        return offerTransitionRuleDao.getRuleById(ruleId)?.toDomain()
    }

    override suspend fun deleteRule(ruleId: UUID) {
        try {
            offerTransitionRuleDao.deleteRule(ruleId)
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun getNextRules(
        sourceOfferId: UUID,
        status: TransactionStatus
    ): List<OfferTransitionRule> {
        try {
            return offerTransitionRuleDao.getNextRules(sourceOfferId, status).map { it.toDomain() }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun getRulesForOffer(offerId: UUID): List<OfferTransitionRule> {
        try {
            return offerTransitionRuleDao.getRulesForOffer(offerId).map { it.toDomain() }
        } catch (e: Exception) {
            throw e
        }
    }
}