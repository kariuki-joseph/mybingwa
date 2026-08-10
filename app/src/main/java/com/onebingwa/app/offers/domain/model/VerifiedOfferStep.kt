package com.onebingwa.app.offers.domain.model

import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.offers.domain.enums.InputKey
import com.onebingwa.app.offers.domain.enums.InputMode
import com.onebingwa.app.offers.domain.enums.StepType

data class VerifiedOfferStep(
    val type: StepType,
    val pattern: String? = null,
    val inputMode: InputMode? = null,
    val inputValue: String? = null,
    val inputKey: String? = null,
)

fun VerifiedOfferStep.isPhoneNumberInput(): Boolean {
    return type == StepType.INPUT && inputKey in setOf(InputKey.BH, InputKey.BH4)
}

fun VerifiedOfferStep.alternatePhoneNumberKey(): String? {
    return when (inputKey) {
        InputKey.BH -> InputKey.BH4
        else -> null
    }
}

fun VerifiedOfferStep.processDynamicInput(transaction: Transaction): String? {
    if (inputKey == null) return null

    return when (inputKey) {
        InputKey.BH -> transaction.customer.phone
        InputKey.BH4 -> transaction.customer.phone.let { phone ->
            if (phone.trim().startsWith("01")) {
                "${phone.take(4)} ${phone.takeLast(6)}"
            } else {
                phone
            }
        }

        InputKey.AMT -> transaction.amount.toString()

        else -> null
    }
}
