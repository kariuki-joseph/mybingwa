package com.example.bingwahybrid.data.models

import com.example.bingwahybrid.data.enums.PrefKey

interface Pref {
    val key: PrefKey
    val value: String
}