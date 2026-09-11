package com.onebingwa.app.offers.infrastructure.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.onebingwa.app.offers.infrastructure.entity.OfferTransitionRuleEntity
import com.onebingwa.app.domain.enums.TransactionStatus
import java.util.UUID

@Dao
interface OfferTransitionRuleDao {
    @Query("SELECT * FROM offer_transition_rules WHERE id = :ruleId")
    suspend fun getRuleById(ruleId: UUID): OfferTransitionRuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: OfferTransitionRuleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateRule(rule: OfferTransitionRuleEntity)

    @Query("DELETE FROM offer_transition_rules WHERE id = :ruleId")
    suspend fun deleteRule(ruleId: UUID)

    @Query(
        """
        SELECT * FROM offer_transition_rules
        WHERE namespace = :namespace AND sourceOfferId = :sourceOfferId AND transactionStatus = :status
        ORDER BY priority ASC, id ASC
        """
    )
    suspend fun getNextRules(
        namespace: String,
        sourceOfferId: UUID,
        status: TransactionStatus
    ): List<OfferTransitionRuleEntity>

    @Query(
        """
        SELECT * FROM offer_transition_rules
        WHERE namespace = :namespace AND sourceOfferId = :offerId
        ORDER BY transactionStatus ASC, priority ASC, id ASC
        """
    )
    suspend fun getRulesForOffer(namespace: String, offerId: UUID): List<OfferTransitionRuleEntity>

    @Query("SELECT * FROM offer_transition_rules WHERE namespace = :namespace")
    suspend fun getRulesByNamespace(namespace: String): List<OfferTransitionRuleEntity>

    @Query("DELETE FROM offer_transition_rules WHERE namespace = :namespace")
    suspend fun deleteByNamespace(namespace: String)
}
