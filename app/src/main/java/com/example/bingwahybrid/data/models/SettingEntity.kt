package com.example.bingwahybrid.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.enums.SettingKey

@Entity(tableName = "settings")
data class SettingEntity(
    @PrimaryKey override val key: SettingKey,
    override val value: String
): Setting