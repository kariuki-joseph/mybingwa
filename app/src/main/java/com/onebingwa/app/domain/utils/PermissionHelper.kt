package com.onebingwa.app.domain.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri

object PermissionHelper {
    private const val PREFS = "permission_helper"
    private const val KEY_SMS_SEND_REQUESTED = "sms_send_requested"

    fun hasPermissions(activity: Activity, permissions: List<String>): Boolean {
        return permissions.all {
            ContextCompat.checkSelfPermission(activity, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun hasSmsSendPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun findActivity(context: Context): Activity? {
        var current: Context? = context
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }

    fun openApplicationDetailsSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = "package:${context.packageName}".toUri()
        }
        context.startActivity(intent)
    }

    fun markSmsSendPermissionRequested(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SMS_SEND_REQUESTED, true)
            .apply()
    }

    fun hasRequestedSmsSendPermission(context: Context): Boolean {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_SMS_SEND_REQUESTED, false)
    }

    /**
     * True when the permission was denied with "Don't ask again" (or equivalent),
     * so [ActivityResultContracts.RequestPermission] will not show a system dialog.
     * Returns false on first ask (never prompted) so callers still launch the request.
     */
    fun isPermissionPermanentlyDenied(
        activity: Activity,
        permission: String,
        hasRequestedBefore: Boolean,
    ): Boolean {
        if (ContextCompat.checkSelfPermission(activity, permission) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        val showRationale =
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        return hasRequestedBefore && !showRationale
    }

    /**
     * Whether launching [Manifest.permission.SEND_SMS] will no-op (no system picker).
     * Uses persisted prior asks so USER_FIXED / don't-ask-again survives process death.
     */
    fun cannotShowSmsPermissionDialog(activity: Activity): Boolean {
        val requested = hasRequestedSmsSendPermission(activity)
        return isPermissionPermanentlyDenied(
            activity,
            Manifest.permission.SEND_SMS,
            hasRequestedBefore = requested,
        )
    }
}
