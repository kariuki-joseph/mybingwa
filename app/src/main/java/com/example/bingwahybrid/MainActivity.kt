// MainActivity.kt
package com.example.bingwahybrid

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.bingwahybrid.data.local.database.AppDatabase
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.repository.AccessibilityRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.services.SmsProcessor
import com.example.bingwahybrid.domain.services.SocketService
import com.example.bingwahybrid.domain.services.UssdAccessibilityService
import com.example.bingwahybrid.domain.workers.AccountHealthCheckWorkManager
import com.example.bingwahybrid.domain.workers.AppUpdateWorkerManager
import com.example.bingwahybrid.domain.workers.SubscriptionUpdateWorkerManager
import com.example.bingwahybrid.presentation.navigation.NavGraph
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.theme.BingwaHybridTheme
import com.example.bingwahybrid.presentation.ui.components.GlobalSnackbarHost
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var database: AppDatabase

    @Inject
    lateinit var smsListener: SmsProcessor

    @Inject
    lateinit var socketService: SocketService

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var accessibilityRepository: AccessibilityRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        socketService.connect()
        requestBatterOptimizationExemption()
        // workers
        AppUpdateWorkerManager.scheduleAppUpdateWorker(this)
        SubscriptionUpdateWorkerManager.scheduleSubscriptionUpdateWorker(this)
        AccountHealthCheckWorkManager.scheduleAccountHealthCheckWorker(this)

        enableEdgeToEdge()
        setContent {
            BingwaHybridTheme {
                Scaffold(
                    snackbarHost = { GlobalSnackbarHost() }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        val navController = rememberNavController()
                        NavGraph(navController = navController)
                        requestAppPermissions(this@MainActivity, navController)
                    }
                }
            }
        }
    }

    private fun requestAppPermissions(activity: Activity, navController: NavController) {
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

        if (permissions.any {
                ContextCompat.checkSelfPermission(
                    activity,
                    it
                ) != PackageManager.PERMISSION_GRANTED
            }) {
            ActivityCompat.requestPermissions(activity, permissions.toArray(arrayOf()), 0)
        }

        lifecycleScope.launch {
            val processingMode = settingsRepository.getProcessingMode()

            if (processingMode == ProcessingMode.ADVANCED) {
                if (!isAccessibilityServiceEnabled(
                        activity,
                        UssdAccessibilityService::class.java
                    )
                ) {
                    navController.navigate(Route.AccessibilityInfo.name)
                }
            }
        }

        lifecycleScope.launch {
            accessibilityRepository.openAccessibilitySettingsFlow.collectLatest {
                if (!isAccessibilityServiceEnabled(
                        activity,
                        UssdAccessibilityService::class.java
                    )
                ) {
                    openSettingsAccessibility(activity)
                }
            }
        }

        lifecycleScope.launch {
            accessibilityRepository.accessibilityServiceConnectedFlow.collectLatest {
                settingsRepository.setProcessingMode(ProcessingMode.ADVANCED)
                navController.navigate(Route.Home.name) {
                    popUpTo(navController.graph.startDestinationId) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }
        }

        lifecycleScope.launch {
            accessibilityRepository.accessibilityStatusRequestFlow.collectLatest {
                val isActive =
                    isAccessibilityServiceEnabled(activity, UssdAccessibilityService::class.java)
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
            intent.data = Uri.parse("package:$packageName")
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