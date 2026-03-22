package com.example.bingwahybrid.presentation.settings.autosave.components

import android.app.Activity
import androidx.activity.compose.ManagedActivityResultLauncher
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.utils.PermissionHelper

fun handleAutoSaveContactsToggle(
    isChecked: Boolean,
    activity: Activity?,
    permissionsLauncher: ManagedActivityResultLauncher<Array<String>, Map<String, @JvmSuppressWildcards Boolean>>,
    updateSetting: (AppSetting, Boolean) -> Unit,
) {
    if (isChecked) {
        val requiredPermissions = listOf(
            android.Manifest.permission.READ_CONTACTS,
            android.Manifest.permission.WRITE_CONTACTS
        )
        if (activity != null && PermissionHelper.hasPermissions(activity, requiredPermissions)) {
            updateSetting(AppSetting.AUTO_SAVE_CONTACTS, true)
        } else {
            permissionsLauncher.launch(requiredPermissions.toTypedArray())
        }
    } else {
        updateSetting(AppSetting.AUTO_SAVE_CONTACTS, false)
    }
}

