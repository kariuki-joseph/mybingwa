package com.example.bingwahybrid.domain.utils

import com.example.bingwahybrid.domain.model.TriggerCondition
import com.example.bingwahybrid.domain.repository.TriggerConditionRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility class to check and handle trigger conditions
 */
@Singleton
class TriggerConditionMatcher @Inject constructor(
    private val triggerConditionRepository: TriggerConditionRepository
) {
    /**
     * Check if there are any trigger conditions matching the provided type and value
     * @param type The trigger type to check
     * @param value The value to match against
     * @return True if a matching trigger condition exists
     */
    suspend fun hasMatchingTriggerCondition(type: String, value: String): Boolean {
        return triggerConditionRepository.findMatchingTriggerConditions(type, value).isNotEmpty()
    }

    /**
     * Get all auto-reply IDs for the matching trigger conditions
     * @param type The trigger type to check
     * @param value The value to match against
     * @return List of auto-reply IDs to use
     */
    suspend fun getMatchingAutoReplyIds(type: String, value: String): List<Long> {
        return triggerConditionRepository
            .findMatchingTriggerConditions(type, value)
            .map { it.autoReplyId }
    }

    /**
     * Creates a new trigger condition and returns its ID
     * @param type The trigger type
     * @param value The trigger value (can be null to match all values of this type)
     * @param autoReplyId The ID of the auto-reply to trigger
     * @return The ID of the newly created trigger condition
     */
    suspend fun createTriggerCondition(type: String, value: String?, autoReplyId: Long): Long {
        val triggerCondition = TriggerCondition(
            type = type,
            value = value,
            autoReplyId = autoReplyId
        )
        return triggerConditionRepository.insertTriggerCondition(triggerCondition)
    }
}
