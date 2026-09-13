package com.onebingwa.app

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.onebingwa.app.applifecycle.domain.AppLifecycleManager
import com.onebingwa.app.transactions.engine.advanced.UssdAccessibilityService
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.settings.domain.repository.AccessibilityRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.home.application.HomeFacade
import com.onebingwa.app.updates.infrastructure.workers.AppUpdateWorkerManager
import com.onebingwa.app.shell.presentation.AppNavGraph
import com.onebingwa.app.shell.presentation.rememberAppNavigator
import com.onebingwa.app.shell.theme.OneBingwaTheme
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var accessibilityRepository: AccessibilityRepository

    @Inject
    lateinit var appLifecycleManager: AppLifecycleManager

    @Inject
    lateinit var homeFacade: HomeFacade

    @Inject
    lateinit var workerCredentials: WorkerCredentialPort

    override fun onCreate(savedInstanceState: Bundle?) {
        // Edge-to-edge: draw behind system bars; keep bars visible (not immersive-sticky).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            ),
        )
        super.onCreate(savedInstanceState)

        requestBatterOptimizationExemption()

        appLifecycleManager.start()
        AppUpdateWorkerManager.scheduleAppUpdateWorker(this)
        connectCentrifugoIfJoined()

        // Runtime permissions are requested contextually (home attention rows,
        // scan-join camera, transaction phone checks) — not blanket on launch.
        observeAccessibilityFlows()
        setContent {
            OneBingwaTheme {
                // Full-bleed surface so canvas draws under status/nav bars.
                // Screens apply statusBars / navigationBars insets to interactive chrome.
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background,
                ) {
                    val navigator = rememberAppNavigator()
                    AppNavGraph(navigator = navigator)
                }
            }
        }
    }

    private fun connectCentrifugoIfJoined() {
        lifecycleScope.launch(Dispatchers.IO) {
            if (workerCredentials.hasCredential()) {
                runCatching { homeFacade.connectCentrifugo() }
            }
        }
    }

    private fun observeAccessibilityFlows() {
        lifecycleScope.launch {
            accessibilityRepository.openAccessibilitySettingsFlow.collectLatest {
                if (!isAccessibilityServiceEnabled(
                        this@MainActivity,
                        UssdAccessibilityService::class.java
                    )
                ) {
                    openSettingsAccessibility(this@MainActivity)
                }
            }
        }

        lifecycleScope.launch {
            accessibilityRepository.accessibilityServiceConnectedFlow.collectLatest {
                settingsRepository.setProcessingMode(ProcessingMode.ADVANCED)
            }
        }

        lifecycleScope.launch {
            accessibilityRepository.accessibilityStatusRequestFlow.collectLatest {
                val isActive =
                    isAccessibilityServiceEnabled(
                        this@MainActivity,
                        UssdAccessibilityService::class.java
                    )
                accessibilityRepository.postAccessibilityServiceStatus(isActive)
            }
        }
    }

    @SuppressLint("BatteryLife")
    private fun requestBatterOptimizationExemption() {
        val packageName = packageName
        val pm = getSystemService(PowerManager::class.java)
        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            intent.data = "package:$packageName".toUri()
            startActivity(intent)
        }
    }

    private fun openSettingsAccessibility(activity: Activity) {
        activity.startActivityForResult(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS), 1)
    }

    private fun isAccessibilityServiceEnabled(
        context: Context,
        serviceClass: Class<out AccessibilityService>,
    ): Boolean {
        val expectedComponentName = ComponentName(context, serviceClass)
        val enabledServicesSetting = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val colonSplitter = enabledServicesSetting.split(":")
        for (enabledService in colonSplitter) {
            val componentName = ComponentName.unflattenFromString(enabledService)
            if (componentName != null && componentName == expectedComponentName) {
                return true
            }
        }
        return false
    }
}
