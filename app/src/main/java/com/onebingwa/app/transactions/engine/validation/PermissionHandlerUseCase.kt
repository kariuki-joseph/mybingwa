package com.onebingwa.app.transactions.engine.validation

import android.app.Activity
import android.content.Context
import androidx.core.app.ActivityCompat
import com.onebingwa.app.domain.utils.PermissionHelper
import javax.inject.Inject

class PermissionHandlerUseCase @Inject constructor(
    private val context: Context,
) {
    fun hasNecessaryPermissions(): Boolean {
        return PermissionHelper.hasUssdDialPermissions(context)
    }

    fun requestNecessaryPermissions(activity: Activity) {
        val missing = buildList {
            if (!hasCallPermissions()) {
                add(android.Manifest.permission.CALL_PHONE)
            }
            if (!hasReadPhoneStatePermissions()) {
                add(android.Manifest.permission.READ_PHONE_STATE)
            }
        }
        if (missing.isEmpty()) return
        ActivityCompat.requestPermissions(
            activity,
            missing.toTypedArray(),
            CALL_PERMISSION_REQUEST_CODE,
        )
    }

    private fun hasCallPermissions(): Boolean {
        return PermissionHelper.hasPermission(context, android.Manifest.permission.CALL_PHONE)
    }

    private fun hasReadPhoneStatePermissions(): Boolean {
        return PermissionHelper.hasPermission(
            context,
            android.Manifest.permission.READ_PHONE_STATE,
        )
    }

    companion object {
        private const val CALL_PERMISSION_REQUEST_CODE = 1
    }
}