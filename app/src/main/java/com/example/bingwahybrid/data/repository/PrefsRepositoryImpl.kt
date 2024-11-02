package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.enums.PrefKey
import com.example.bingwahybrid.data.preferences.SharedPrefsManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrefsRepositoryImpl @Inject constructor(
    private val sharedPrefsManager: SharedPrefsManager,
) : PrefsRepository {

    override fun setOnBoardingCompleted() {
        sharedPrefsManager.set<Boolean>(PrefKey.ONBOARDING_COMPLETE.name, true)
    }

    override fun isOnBoardingCompleted(): Boolean {
        return sharedPrefsManager.get<Boolean>(PrefKey.ONBOARDING_COMPLETE.name, false)
    }

    override fun setUssdSimSlot(slot: Int) {
        sharedPrefsManager.set<Int>(PrefKey.USSD_SIM_SLOT.name, slot)
    }

    override fun getUssdSimSlot(): Int {
        return sharedPrefsManager.get<Int>(PrefKey.USSD_SIM_SLOT.name, 1)
    }

    override fun addPaymentsSimSlot(slot: Int) {
        val slots = getPaymentsSimSlots().toMutableList()
        if (!slots.contains(slot)) {
            slots.add(slot)
            sharedPrefsManager.set<String>(PrefKey.PAYMENTS_SIM_SLOTS.name, slots.joinToString(","))
        }
    }

    override fun getPaymentsSimSlots(): List<Int> {
        val slotsString = sharedPrefsManager.get<String>(PrefKey.PAYMENTS_SIM_SLOTS.name, "")
        return if (slotsString.isEmpty()) {
            emptyList()
        } else {
            slotsString.split(",").map { it.toInt() }
        }
    }

    override fun setAppActive(isActive: Boolean) {
        sharedPrefsManager.set(PrefKey.APP_ACTIVE.name, isActive)
    }

    override fun isAppActive(): Boolean {
        return sharedPrefsManager.get(PrefKey.APP_ACTIVE.name, false)
    }
}