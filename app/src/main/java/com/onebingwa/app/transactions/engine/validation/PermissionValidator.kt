package com.onebingwa.app.transactions.engine.validation

import android.app.Activity
import android.content.Context
import android.util.Log
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.utils.PermissionHelper
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.engine.validation.enums.ValidationResult
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "PermissionValidator"

@Singleton
class PermissionValidator @Inject constructor(
    private val permissionHandler: PermissionHandlerUseCase,
    @param:ApplicationContext private val context: Context
) : TransactionValidator {
    override suspend fun validate(transaction: Transaction): ValidationResult {
        if (permissionHandler.hasNecessaryPermissions()) {
            return ValidationResult.Success
        }

        val activity = context as? Activity ?: PermissionHelper.findActivity(context)
        if (activity != null) {
            permissionHandler.requestNecessaryPermissions(activity)
        } else {
            Log.w(
                TAG,
                "Missing CALL_PHONE or READ_PHONE_STATE; cannot prompt without an Activity",
            )
        }
        return ValidationResult.Failure(TransactionStatus.FAILED, "Missing necessary permissions")
    }
}