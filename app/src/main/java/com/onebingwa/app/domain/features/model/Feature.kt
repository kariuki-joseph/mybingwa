package com.onebingwa.app.domain.features.model

data class Feature(
    val id: String,
    val code: String,
    val name: String,
    val description: String,
    val requiresPurchase: Boolean,
    val isActive: Boolean
)
