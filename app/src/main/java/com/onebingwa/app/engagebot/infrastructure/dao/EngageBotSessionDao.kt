package com.onebingwa.app.engagebot.infrastructure.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.onebingwa.app.engagebot.infrastructure.entities.EngageBotSessionEntity

@Dao
interface EngageBotSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun startSession(entity: EngageBotSessionEntity)

    @Query(
        """
        SELECT * FROM engage_bot_session
        WHERE customerId = :customerId AND isActive = 1
        LIMIT 1
    """
    )
    suspend fun getActiveSession(customerId: String): EngageBotSessionEntity?

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM engage_bot_session
            WHERE customerId = :customerId AND isActive = 1
        )
    """
    )
    suspend fun hasActiveSession(customerId: String): Boolean

    @Query(
        """
        UPDATE engage_bot_session
        SET isActive = 0
        WHERE customerId = :customerId AND isActive = 1
    """
    )
    suspend fun endSession(customerId: String)

    @Query(
        """
        UPDATE engage_bot_session
        SET invalidAttemptCount = invalidAttemptCount + 1,
            lastInteractionTime = :time
        WHERE customerId = :customerId AND isActive = 1
    """
    )
    suspend fun incrementInvalidAttempt(
        customerId: String,
        time: Long
    )

    @Query("DELETE FROM engage_bot_session WHERE customerId = :customerId")
    suspend fun deleteSessionForCustomer(customerId: String)
}