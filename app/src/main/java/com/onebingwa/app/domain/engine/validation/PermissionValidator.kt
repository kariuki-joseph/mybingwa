package com.onebingwa.app.domain.engine.validation

import android.app.Activity
import android.content.Context
import com.onebingwa.app.domain.engine.validation.enums.ValidationResult
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.usecase.PermissionHandlerUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionValidator @Inject constructor(
    private val permissionHandler: PermissionHandlerUseCase,
    @ApplicationContext private val context: Context
) : TransactionValidator {
    override suspend fun validate(transaction: Transaction): ValidationResult {
        return if (!permissionHandler.hasNecessaryPermissions()) {
            permissionHandler.requestNecessaryPermissions(context as Activity)
            ValidationResult.Failure(TransactionStatus.FAILED, "Missing necessary permissions")
        } else ValidationResult.Success
    }
}