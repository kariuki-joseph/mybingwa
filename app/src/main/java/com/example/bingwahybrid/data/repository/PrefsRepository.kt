package com.example.bingwahybrid.data.repository

interface PrefsRepository {

    fun setOnBoardingCompleted()

    fun isOnBoardingCompleted(): Boolean

    fun setUssdSimSlot(slot: Int)

    fun getUssdSimSlot(): Int

    fun addPaymentsSimSlot(slot: Int)

    fun getPaymentsSimSlots(): List<Int>
}