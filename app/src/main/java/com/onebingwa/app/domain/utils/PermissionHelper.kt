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
import androidx.core.content.edit
import androidx.core.net.toUri

object PermissionHelper {
    private const val PREFS = "permission_helper"
    private const val KEY_SMS_SEND_REQUESTED = "sms_send_requested"
    private const val KEY_USSD_PERMISSIONS_REQUESTED = "ussd_permissions_requested"

    fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun openOverlayPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            "package:${context.packageName}".toUri(),
        )
        if (context !is Activity) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun hasSmsSendPermission(context: Context): Boolean {
        return hasPermission(context, Manifest.permission.SEND_SMS)
    }

    fun hasUssdDialPermissions(context: Context): Boolean {
        return hasPermission(context, Manifest.permission.CALL_PHONE) &&
            hasPermission(context, Manifest.permission.READ_PHONE_STATE)
    }

    fun hasPermission(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) ==
            PackageManager.PERMISSION_GRANTED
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
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(intent)
    }

    fun markSmsSendPermissionRequested(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit {
                putBoolean(KEY_SMS_SEND_REQUESTED, true)
            }
    }

    fun hasRequestedSmsSendPermission(context: Context): Boolean {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_SMS_SEND_REQUESTED, false)
    }

    fun markUssdPermissionsRequested(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit {
                putBoolean(KEY_USSD_PERMISSIONS_REQUESTED, true)
            }
    }

    fun hasRequestedUssdPermissions(context: Context): Boolean {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_USSD_PERMISSIONS_REQUESTED, false)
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

    fun cannotShowUssdPermissionDialog(activity: Activity): Boolean {
        val requested = hasRequestedUssdPermissions(activity)
        return isPermissionPermanentlyDenied(
            activity,
            Manifest.permission.CALL_PHONE,
            hasRequestedBefore = requested,
        ) || isPermissionPermanentlyDenied(
            activity,
            Manifest.permission.READ_PHONE_STATE,
            hasRequestedBefore = requested,
        )
    }
}
