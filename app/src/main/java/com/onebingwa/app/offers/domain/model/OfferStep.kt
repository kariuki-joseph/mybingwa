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
    /** Never null; empty = no tags. Unknown tags are ignored. */
    val tags: List<String> = emptyList(),
) {
    fun isPhoneNumberInput(): Boolean {
        return type == StepType.INPUT && inputKey in PHONE_NUMBER_KEYS
    }

    /** Exact match for the checkout tag (server-normalized lowercase). */
    fun requiresCheckoutGate(): Boolean = tags.contains(StepTags.CHECKOUT)

    fun copy(
        type: StepType = this.type,
        pattern: String? = this.pattern,
        inputMode: InputMode? = this.inputMode,
        inputValue: String? = this.inputValue,
        inputKey: InputKey? = this.inputKey,
        tags: List<String> = this.tags,
    ): OfferStep = OfferStep(
        type = type,
        pattern = pattern,
        inputMode = inputMode,
        inputValue = inputValue,
        inputKey = inputKey,
        tags = tags,
    )

    companion object {
        private val PHONE_NUMBER_KEYS = setOf(InputKey.BH)

        fun create(
            type: StepType = StepType.SELECT,
            pattern: String? = null,
            inputMode: InputMode? = null,
            inputValue: String? = null,
            inputKey: InputKey? = null,
            tags: List<String> = emptyList(),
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
                tags = normalizeTags(tags),
            )
        }

        fun reconstitute(
            type: StepType,
            pattern: String? = null,
            inputMode: InputMode? = null,
            inputValue: String? = null,
            inputKey: InputKey? = null,
            tags: List<String>? = null,
        ): OfferStep = OfferStep(
            type = type,
            pattern = pattern,
            inputMode = inputMode,
            inputValue = inputValue,
            inputKey = inputKey,
            tags = normalizeTags(tags),
        )

        /** Tolerant: missing/null → empty. Does not validate format (server owns that). */
        fun normalizeTags(tags: List<String>?): List<String> =
            tags?.mapNotNull { it.trim().takeIf { t -> t.isNotEmpty() } }.orEmpty()
    }
}
