package com.example.bingwahybrid.domain.repository

import java.util.Queue

interface UssdStepsRepository {
    fun getSteps(): Queue<String>
    fun addSteps(steps: List<String>)
    fun pollStep(): String?
    fun isEmpty(): Boolean
    fun clearSteps()
}