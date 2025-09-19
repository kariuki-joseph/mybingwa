package com.example.bingwahybrid.data.local.converter

import androidx.room.TypeConverter
import com.example.bingwahybrid.domain.statistics.enums.StatisticsType
import com.example.bingwahybrid.domain.enums.OfferSettingKey

class Converters {
    @TypeConverter
    fun fromStatisticsType(type: StatisticsType): String {
        return type.name
    }

    @TypeConverter
    fun toStatisticsType(value: String): StatisticsType {
        return enumValueOf(value)
    }
}