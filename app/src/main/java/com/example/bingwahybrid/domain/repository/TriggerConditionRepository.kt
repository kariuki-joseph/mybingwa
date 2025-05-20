package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.TriggerCondition
import kotlinx.coroutines.flow.Flow

interface TriggerConditionRepository {

    suspend fun insertTriggerCondition(triggerCondition: TriggerCondition): Long

    suspend fun insertAllTriggerConditions(triggerConditions: List<TriggerCondition>): List<Long>

    suspend fun updateTriggerCondition(triggerCondition: TriggerCondition)

    suspend fun deleteTriggerCondition(triggerCondition: TriggerCondition)

    suspend fun deleteTriggerConditionById(id: Long)

    suspend fun getTriggerConditionById(id: Long): TriggerCondition?

    fun getAllTriggerConditionsFlow(): Flow<List<TriggerCondition>>

    suspend fun getAllTriggerConditions(): List<TriggerCondition>

    suspend fun getTriggerConditionsByAutoReplyId(autoReplyId: Long): List<TriggerCondition>

    suspend fun getTriggerConditionsByType(type: String): List<TriggerCondition>

    suspend fun getTriggerConditionsByTypeAndValuePattern(type: String, valuePattern: String): List<TriggerCondition>

    /**
     * Finds matching trigger conditions for a given type and value
     */
    suspend fun findMatchingTriggerConditions(type: String, value: String): List<TriggerCondition>
}
