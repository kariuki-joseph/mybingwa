package com.onebingwa.app.transactions.ussd.infrastructure.repository

import com.onebingwa.app.transactions.ussd.domain.repository.UssdStepsRepository
import java.util.LinkedList
import java.util.Queue
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UssdStepsRepositoryImpl @Inject constructor() : UssdStepsRepository {
    private val ussdSteps: Queue<String> = LinkedList()

    override fun getSteps(): Queue<String> = LinkedList(ussdSteps)

    override fun addSteps(steps: List<String>) {
        ussdSteps.clear()
        ussdSteps.addAll(steps)
    }

    override fun peekStep(): String? = ussdSteps.peek()

    override fun pollStep(): String? = ussdSteps.poll()

    override fun isEmpty(): Boolean = ussdSteps.isEmpty()
    override fun clearSteps() {
        ussdSteps.clear()
    }
}