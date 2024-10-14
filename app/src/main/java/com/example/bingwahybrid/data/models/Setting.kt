package com.example.bingwahybrid.data.models

import com.example.bingwahybrid.data.enums.SettingKey

interface Setting {
    val key: SettingKey
    val value: String
}