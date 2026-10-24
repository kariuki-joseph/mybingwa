package com.onebingwa.app.transactions.ussd.domain.repository

import java.util.Queue

interface UssdStepsRepository {
    fun getSteps(): Queue<String>
    fun addSteps(steps: List<String>)
    fun peekStep(): String?
    fun pollStep(): String?
    fun isEmpty(): Boolean
    fun clearSteps()
}