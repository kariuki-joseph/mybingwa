package com.onebingwa.app.settings.presentation

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.onebingwa.app.domain.utils.PermissionHelper
import com.onebingwa.app.home.components.GlyphBadge
import com.onebingwa.app.home.components.GroupedSurface
import com.onebingwa.app.home.components.PrimaryButton
import com.onebingwa.app.home.components.ScreenTopBar

private data class SmsGuideStep(
    val icon: ImageVector,
    val tint: Color,
    val title: String,
)

/**
 * Shown only when the system SMS permission dialog cannot be displayed
 * (permanently denied / don't-ask-again). Guides the user into App info → SMS.
 */
@Composable
fun SmsPermissionInfoScreen(
    onBack: () -> Unit,
    onGranted: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasSmsSendPermission by remember {
        mutableStateOf(PermissionHelper.hasSmsSendPermission(context))
    }

    fun refreshPermission() {
        hasSmsSendPermission = PermissionHelper.hasSmsSendPermission(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshPermission()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(hasSmsSendPermission) {
        if (hasSmsSendPermission) onGranted()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenTopBar(title = "SMS sending", onBack = onBack)
        Text(
            text = "Follow the steps below to enable SMS sending",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 32.dp, end = 32.dp, top = 6.dp, bottom = 10.dp),
        )

        GroupedSurface(modifier = Modifier.padding(horizontal = 16.dp)) {
            SmsGuideTimeline(includeRestrictedSettingsStep = Build.VERSION.SDK_INT >= 35)
        }

        Spacer(modifier = Modifier.height(28.dp))
        PrimaryButton(
            text = "Open Settings",
            onClick = { PermissionHelper.openApplicationDetailsSettings(context) },
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SmsGuideTimeline(includeRestrictedSettingsStep: Boolean) {
    val steps = buildList {
        add(SmsGuideStep(Icons.Filled.Apps, Color(0xFF8E8E93), "App info"))
        if (includeRestrictedSettingsStep) {
            add(
                SmsGuideStep(
                    Icons.Filled.LockOpen,
                    Color(0xFFFF9500),
                    "Allow restricted settings (if shown)",
                ),
            )
        }
        add(SmsGuideStep(Icons.Filled.TouchApp, Color(0xFF007AFF), "Permissions"))
        add(SmsGuideStep(Icons.Filled.Sms, Color(0xFF00A651), "SMS"))
        add(SmsGuideStep(Icons.Filled.ToggleOn, Color(0xFF34C759), "Allow"))
    }
    val lineColor = MaterialTheme.colorScheme.onSurfaceVariant
    val surface = MaterialTheme.colorScheme.surface

    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
        steps.forEachIndexed { index, step ->
            val isLast = index == steps.lastIndex
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GlyphBadge(icon = step.icon, tint = step.tint)
                    if (!isLast) {
                        Box(
                            modifier = Modifier
                                .width(29.dp)
                                .height(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .fillMaxHeight()
                                    .background(lineColor, RoundedCornerShape(1.5.dp)),
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDownward,
                                contentDescription = null,
                                tint = lineColor,
                                modifier = Modifier
                                    .size(18.dp)
                                    .background(surface),
                            )
                        }
                    }
                }
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(start = 12.dp, top = 4.dp),
                )
            }
        }
    }
}
