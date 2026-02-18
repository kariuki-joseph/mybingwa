package com.example.bingwahybrid.data.repository

import android.util.Log
import com.example.bingwahybrid.data.enums.PrefKey
import com.example.bingwahybrid.data.local.dao.PrefsDao
import com.example.bingwahybrid.data.local.entity.PrefEntity
import com.example.bingwahybrid.data.local.preferences.SharedPrefsManager
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.utils.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SettingsRepositoryImpl"

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val sharedPrefsManager: SharedPrefsManager,
    private val prefsDao: PrefsDao,
) : SettingsRepository {
    private val _processingMode = MutableStateFlow(ProcessingMode.EXPRESS)
    override val processingMode: StateFlow<ProcessingMode> = _processingMode.asStateFlow()

    private val _hybridPortalActive = MutableStateFlow(false)
    override val hybridPortalActive: StateFlow<Boolean> = _hybridPortalActive.asStateFlow()

    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    init {
        repositoryScope.launch {
            val initialValue = prefsDao.getSetting(AppSetting.HYBRID_PORTAL_ACTIVE.name)
            _hybridPortalActive.value = initialValue?.value?.toBoolean() ?: false
        }

        repositoryScope.launch {
            prefsDao.observeSetting(AppSetting.HYBRID_PORTAL_ACTIVE.name)
                .collect { prefEntity ->
                    _hybridPortalActive.value = prefEntity?.value?.toBoolean() ?: false
                }
        }
    }

    override suspend fun saveSetting(setting: AppSetting, value: String) {
        val pref = PrefEntity(setting.name, value)
        prefsDao.set(pref)

        if (setting == AppSetting.HYBRID_PORTAL_ACTIVE) {
            _hybridPortalActive.value = value.toBoolean()
        }
    }

    override suspend fun getSetting(setting: AppSetting): String {
        val pref = prefsDao.getSetting(setting.name)
        return pref?.value ?: ""
    }

    override suspend fun setOnBoardingCompleted() {
        sharedPrefsManager.set<Boolean>(PrefKey.ONBOARDING_COMPLETE.name, true)
    }

    override suspend fun isOnBoardingCompleted(): Boolean {
        return sharedPrefsManager.get<Boolean>(PrefKey.ONBOARDING_COMPLETE.name, false)
    }

    override suspend fun setProcessingMode(processingMode: ProcessingMode) {
        try {
            val setting = PrefEntity(
                key = AppSetting.APP_PROCESSING_MODE.name,
                value = processingMode.name
            )
            prefsDao.set(setting)
            _processingMode.value = processingMode
        } catch (e: Exception) {
            Log.e(TAG, "setAppProcessingMode", e)
            throw e
        }
    }

    override suspend fun getProcessingMode(): ProcessingMode {
        return try {
            val processingModeStr = prefsDao.getSetting(AppSetting.APP_PROCESSING_MODE.name)
                ?: return ProcessingMode.EXPRESS.also { _processingMode.value = it }

            ProcessingMode.valueOf(processingModeStr.value).also { _processingMode.value = it }
        } catch (e: Exception) {
            Log.e(TAG, "getAppProcessingMode", e)
            ProcessingMode.EXPRESS.also { _processingMode.value = it }
        }
    }
}