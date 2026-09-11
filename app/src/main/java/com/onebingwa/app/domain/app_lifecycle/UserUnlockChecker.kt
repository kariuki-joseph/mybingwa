package com.onebingwa.app.domain.app_lifecycle

import android.content.Context
import android.os.UserManager

fun interface UserUnlockChecker {
    fun isUserUnlocked(): Boolean

    companion object {
        fun from(context: Context): UserUnlockChecker = UserUnlockChecker {
            isCredentialUnlocked(context)
        }

        fun isCredentialUnlocked(context: Context): Boolean {
            val userManager = context.getSystemService(UserManager::class.java) ?: return false
            return userManager.isUserUnlocked
        }
    }
}
