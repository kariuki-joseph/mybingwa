package com.onebingwa.app.domain.ussd.enums

sealed class StepAction(val index: String?) {
    class TargetFound(index: String) : StepAction(index)
    class More(index: String) : StepAction(index)
}