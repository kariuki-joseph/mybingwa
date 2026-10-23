package com.onebingwa.app.kubelet.infrastructure.adapter

import android.content.Context
import com.onebingwa.app.domain.utils.PermissionHelper
import com.onebingwa.app.kubelet.application.ports.outbound.NodeCapabilityPort
import com.onebingwa.app.settings.domain.repository.AccessibilitySettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidNodeCapabilityProbe @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val accessibility: AccessibilitySettingsRepository,
) : NodeCapabilityPort {

    override fun canRunUssd(): Boolean =
        PermissionHelper.hasUssdDialPermissions(context) &&
            accessibility.isAccessibilityServiceEnabled.value

    override fun canSendMessages(): Boolean =
        PermissionHelper.hasSmsSendPermission(context)
}
