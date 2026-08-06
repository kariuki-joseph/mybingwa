package com.onebingwa.app

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.onebingwa.app.domain.app_lifecycle.AppLifecycleManager
import com.onebingwa.app.domain.engine.advanced.UssdAccessibilityService
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.domain.settings.repository.AccessibilityRepository
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.services.ConnectIdScheduler
import com.onebingwa.app.domain.workers.AppUpdateWorkerManager
import com.onebingwa.app.infrastructure.accountHealth.workers.managers.AccountHealthCheckWorkManager
import com.onebingwa.app.infrastructure.security.workers.managers.TokenExpirationCheckWorkManager
import com.onebingwa.app.infrastructure.security.workers.managers.TokenRefreshWorkManager
import com.onebingwa.app.infrastructure.socket.services.SocketForegroundService
import com.onebingwa.app.presentation.navigation.AppNavGraph
import com.onebingwa.app.presentation.theme.OneBingwaTheme
import dagger.hilt.android.AndroidEntryPoint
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
    lateinit var connectIdScheduler: ConnectIdScheduler

    private val requestPermissionsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val allGranted = permissions.all { it.value }

            if (!allGranted) {
                Toast.makeText(
                    this,
                    "Some permissions denied. App may not work as intended",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestBatterOptimizationExemption()

        appLifecycleManager.start()
        connectToSocketService()
        AppUpdateWorkerManager.scheduleAppUpdateWorker(this)
        AccountHealthCheckWorkManager.scheduleAccountHealthCheckWorker(this)
        TokenExpirationCheckWorkManager.scheduleImmediateTokenCheck(this)
        TokenExpirationCheckWorkManager.scheduleTokenExpirationCheck(this)
        TokenRefreshWorkManager.scheduleTokenRefresh(this)
        connectIdScheduler.scheduleConnectIdGeneration()

        requestAppPermissions()
        observeAccessibilityFlows()
        enableEdgeToEdge()
        setContent {
            OneBingwaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                        .safeDrawingPadding(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background,
                ) {
                    val navController = rememberNavController()
                    AppNavGraph(navController = navController)
                }
            }
        }
    }

    private fun requestAppPermissions() {
        val permissions = arrayListOf(
            android.Manifest.permission.CALL_PHONE,
            android.Manifest.permission.READ_PHONE_STATE,
            android.Manifest.permission.READ_SMS,
            android.Manifest.permission.RECEIVE_SMS,
            android.Manifest.permission.SEND_SMS,
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        requestPermissionsLauncher.launch(permissions.toTypedArray())
    }

    private fun observeAccessibilityFlows() {
        lifecycleScope.launch {
            val processingMode = settingsRepository.getProcessingMode()

            if (processingMode == ProcessingMode.ADVANCED) {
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

    private fun connectToSocketService() {
        try {
            val intent = Intent(this, SocketForegroundService::class.java).apply {
                action = SocketForegroundService.ACTION_CONNECT
            }

            ContextCompat.startForegroundService(this, intent)
        } catch (e: Exception) {
            Log.e("MainActivity", "Failed to start foreground service: ${e.message}", e)
        }
    }
}
