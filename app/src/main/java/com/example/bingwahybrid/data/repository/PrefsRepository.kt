package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.PrefsDao
import com.example.bingwahybrid.data.enums.PrefKey
import com.example.bingwahybrid.data.preferences.SharedPrefsManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrefsRepository @Inject constructor(
    private val prefsDao: PrefsDao,
    private val sharedPrefsManager: SharedPrefsManager
) {

    fun setOnBoardingCompleted() {
        sharedPrefsManager.set<Boolean>(PrefKey.ONBOARDING_COMPLETE.name, true)
    }

    fun isOnBoardingCompleted(): Boolean {
        return sharedPrefsManager.get<Boolean>(PrefKey.ONBOARDING_COMPLETE.name, false)
    }

    fun setUssdSimSlot(slot: Int) {
        sharedPrefsManager.set<Int>(PrefKey.USSD_SIM_SLOT.name, slot)
    }

    fun getUssdSimSlot(): Int {
        return sharedPrefsManager.get<Int>(PrefKey.USSD_SIM_SLOT.name, 1)
    }

    fun addPaymentsSimSlot(slot: Int) {
        val slots = getPaymentsSimSlots().toMutableList()
        if (!slots.contains(slot)) {
            slots.add(slot)
            sharedPrefsManager.set<String>(PrefKey.PAYMENTS_SIM_SLOTS.name, slots.joinToString(","))
        }
    }

    fun getPaymentsSimSlots(): List<Int> {
        val slotsString = sharedPrefsManager.get<String>(PrefKey.PAYMENTS_SIM_SLOTS.name, "")
        return if (slotsString.isEmpty()) {
            emptyList()
        } else {
            slotsString.split(",").map { it.toInt() }
        }
    }
}