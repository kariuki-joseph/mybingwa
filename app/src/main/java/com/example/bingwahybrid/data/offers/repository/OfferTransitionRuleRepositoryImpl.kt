package com.example.bingwahybrid.data.offers.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.bingwahybrid.data.offers.mappers.toDomain
import com.example.bingwahybrid.data.offers.mappers.toEntity
import com.example.bingwahybrid.data.offers.dao.OfferTransitionRuleDao
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.offers.workflows.DuplicateOfferTransitionRuleException
import com.example.bingwahybrid.domain.offers.workflows.model.OfferTransitionRule
import com.example.bingwahybrid.domain.offers.workflows.repository.OfferTransitionRuleRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfferTransitionRuleRepositoryImpl @Inject constructor(
    private val offerTransitionRuleDao: OfferTransitionRuleDao
) : OfferTransitionRuleRepository {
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