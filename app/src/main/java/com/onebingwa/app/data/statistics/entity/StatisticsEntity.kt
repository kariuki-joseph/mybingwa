package com.onebingwa.app.data.statistics.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.onebingwa.app.domain.statistics.enums.StatisticsType

@Entity(tableName = "statistics")
data class StatisticsEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: StatisticsType,
    val referenceId: String? = null,
    val value: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val metadata: String? = null
)