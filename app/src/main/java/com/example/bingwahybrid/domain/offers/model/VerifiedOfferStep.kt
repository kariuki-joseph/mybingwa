package com.example.bingwahybrid.domain.offers.model

import com.example.bingwahybrid.domain.offers.enums.InputMode
import com.example.bingwahybrid.domain.offers.enums.StepType

data class VerifiedOfferStep(
    val type: StepType,
    val pattern: String? = null,
    val inputMode: InputMode? = null,
    val inputValue: String? = null,
    val inputKey: String? = null,
)