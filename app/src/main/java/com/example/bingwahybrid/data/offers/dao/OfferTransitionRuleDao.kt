package com.example.bingwahybrid.data.offers.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.bingwahybrid.data.offers.entity.OfferTransitionRuleEntity
import com.example.bingwahybrid.domain.enums.TransactionStatus
import java.util.UUID

@Dao
interface OfferTransitionRuleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: OfferTransitionRuleEntity)

    @Query("DELETE FROM offer_transition_rules WHERE id = :ruleId")
    suspend fun deleteRule(ruleId: UUID)

    @Query("""
        SELECT * FROM offer_transition_rules
        WHERE sourceOfferId = :sourceOfferId AND transactionStatus = :status
        ORDER BY priority ASC
    """)
    suspend fun getNextRules(
        sourceOfferId: UUID,
        status: TransactionStatus
    ): List<OfferTransitionRuleEntity>

    @Query("SELECT * FROM offer_transition_rules WHERE sourceOfferId = :offerId")
    suspend fun getRulesForOffer(offerId: UUID): List<OfferTransitionRuleEntity>
}