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
}