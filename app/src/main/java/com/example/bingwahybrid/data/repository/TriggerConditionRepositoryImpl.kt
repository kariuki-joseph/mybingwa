package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.local.dao.TriggerConditionDao
import com.example.bingwahybrid.data.local.entity.TriggerConditionEntity
import com.example.bingwahybrid.domain.model.TriggerCondition
import com.example.bingwahybrid.domain.repository.TriggerConditionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TriggerConditionRepositoryImpl @Inject constructor(
    private val triggerConditionDao: TriggerConditionDao
) : TriggerConditionRepository {

    override suspend fun insertTriggerCondition(triggerCondition: TriggerCondition): Long {
        return triggerConditionDao.insert(triggerCondition.toEntity())
    }

    override suspend fun insertAllTriggerConditions(triggerConditions: List<TriggerCondition>): List<Long> {
        return triggerConditionDao.insertAll(triggerConditions.map { it.toEntity() })
    }

    override suspend fun updateTriggerCondition(triggerCondition: TriggerCondition) {
        triggerConditionDao.update(triggerCondition.toEntity())
    }

    override suspend fun deleteTriggerCondition(triggerCondition: TriggerCondition) {
        triggerConditionDao.delete(triggerCondition.toEntity())
    }

    override suspend fun deleteTriggerConditionById(id: Long) {
        triggerConditionDao.deleteById(id)
    }

    override suspend fun getTriggerConditionById(id: Long): TriggerCondition? {
        return triggerConditionDao.getById(id)?.toDomain()
    }

    override fun getAllTriggerConditionsFlow(): Flow<List<TriggerCondition>> {
        return triggerConditionDao.getAllFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getAllTriggerConditions(): List<TriggerCondition> {
        return triggerConditionDao.getAll().map { it.toDomain() }
    }

    override suspend fun getTriggerConditionsByAutoReplyId(autoReplyId: Long): List<TriggerCondition> {
        return triggerConditionDao.getAllByAutoReplyId(autoReplyId).map { it.toDomain() }
    }

    override suspend fun getTriggerConditionsByType(type: String): List<TriggerCondition> {
        return triggerConditionDao.getAllByType(type).map { it.toDomain() }
    }

    override suspend fun getTriggerConditionsByTypeAndValuePattern(
        type: String,
        valuePattern: String
    ): List<TriggerCondition> {
        return triggerConditionDao.getByTypeAndValuePattern(type, valuePattern).map { it.toDomain() }
    }

    override suspend fun findMatchingTriggerConditions(type: String, value: String): List<TriggerCondition> {
        // Get all triggers for the specified type
        val typeMatches = triggerConditionDao.getAllByType(type)

        // Filter for matching values - a trigger matches if:
        // 1. Its value is null (matches all values of the specified type)
        // 2. Its value exactly matches the provided value
        // 3. Its value contains multiple options separated by pipes (|) and one matches
        return typeMatches.filter { entity ->
            when {
                // Case 1: null value matches everything for this type
                entity.value == null -> true

                // Case 2: Exact match
                entity.value == value -> true

                // Case 3: Pipe-separated options
                entity.value.contains("|") -> {
                    val options = entity.value.split("|")
                    options.any { it.trim() == value }
                }

                // No match
                else -> false
            }
        }.map { it.toDomain() }
    }

    // Extension functions for mapping between domain and entity
    private fun TriggerCondition.toEntity(): TriggerConditionEntity {
        return TriggerConditionEntity(
            id = id,
            type = type,
            value = value,
            autoReplyId = autoReplyId
        )
    }

    private fun TriggerConditionEntity.toDomain(): TriggerCondition {
        return TriggerCondition(
            id = id,
            type = type,
            value = value,
            autoReplyId = autoReplyId
        )
    }
}
