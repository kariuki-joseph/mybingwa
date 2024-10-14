package com.example.bingwahybrid.data.models

import com.example.bingwahybrid.data.enums.PrefKey

interface Setting {
    val key: PrefKey
    val value: String
}