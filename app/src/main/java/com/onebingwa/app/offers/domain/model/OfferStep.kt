package com.onebingwa.app.offers.domain.model

import com.onebingwa.app.offers.domain.enums.InputKey
import com.onebingwa.app.offers.domain.enums.InputMode
import com.onebingwa.app.offers.domain.enums.StepType

class OfferStep private constructor(
    val type: StepType,
    val pattern: String? = null,
    val inputMode: InputMode? = null,
    val inputValue: String? = null,
    val inputKey: InputKey? = null,
) {
    fun isPhoneNumberInput(): Boolean {
        return type == StepType.INPUT && inputKey in PHONE_NUMBER_KEYS
    }

    fun resolveInputValue(phoneNumber: String?, amount: String?): String? {
        if (inputMode == InputMode.STATIC) return inputValue
        if (inputMode != InputMode.DYNAMIC || inputKey == null) return null

        return when (inputKey) {
            InputKey.BH -> phoneNumber
            InputKey.AMT -> amount
        }
    }

    fun copy(
        type: StepType = this.type,
        pattern: String? = this.pattern,
        inputMode: InputMode? = this.inputMode,
        inputValue: String? = this.inputValue,
        inputKey: InputKey? = this.inputKey,
    ): OfferStep = OfferStep(
        type = type,
        pattern = pattern,
        inputMode = inputMode,
        inputValue = inputValue,
        inputKey = inputKey,
    )

    companion object {
        private val PHONE_NUMBER_KEYS = setOf(InputKey.BH)

        fun create(
            type: StepType = StepType.SELECT,
            pattern: String? = null,
            inputMode: InputMode? = null,
            inputValue: String? = null,
            inputKey: InputKey? = null,
        ): OfferStep {
            if (type == StepType.INPUT) {
                requireNotNull(inputMode) { "INPUT steps require an inputMode" }
                if (inputMode == InputMode.STATIC) {
                    require(!inputValue.isNullOrBlank()) { "STATIC input mode requires an inputValue" }
                } else if (inputMode == InputMode.DYNAMIC) {
                    requireNotNull(inputKey) { "DYNAMIC input mode requires an inputKey" }
                }
            }

            return OfferStep(
                type = type,
                pattern = pattern?.trim()?.takeIf { it.isNotEmpty() },
                inputMode = inputMode,
                inputValue = inputValue?.trim()?.takeIf { it.isNotEmpty() },
                inputKey = inputKey,
            )
        }

        fun reconstitute(
            type: StepType,
            pattern: String? = null,
            inputMode: InputMode? = null,
            inputValue: String? = null,
            inputKey: InputKey? = null,
        ): OfferStep = OfferStep(
            type = type,
            pattern = pattern,
            inputMode = inputMode,
            inputValue = inputValue,
            inputKey = inputKey,
        )
    }
}