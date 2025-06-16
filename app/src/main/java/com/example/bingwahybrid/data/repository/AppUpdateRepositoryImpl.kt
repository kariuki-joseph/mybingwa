package com.example.bingwahybrid.data.repository

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.model.UpdateState
import com.example.bingwahybrid.domain.repository.AppUpdateRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.utils.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

private const val TAG = "AppUpdateRepositoryImpl"
class AppUpdateRepositoryImpl @Inject constructor(
    private val context: Context,
    private val apiService: ApiService,
    private val settingsRepository: SettingsRepository,
) : AppUpdateRepository {
    private val currentAppVersion = Constants.APP_VERSION

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Loading)
    override val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    override suspend fun checkForUpdates() {
        _updateState.value = UpdateState.Loading
        try {
            val response = apiService.getLatestAppVersion()
            if (response.isSuccessful) {
                response.body()?.data?.let { latestVersion ->
                    val latestVersionString = latestVersion.versionCode
                    val comparisonResult =
                        compareVersionStrings(currentAppVersion, latestVersionString)
                    when {
                        comparisonResult < 0 -> {
                            _updateState.value =
                                UpdateState.UpdateRequired(
                                    latestVersion.apkUrl,
                                    latestVersion.changelog,
                                    latestVersion.isMandatory,
                                    latestVersion.versionCode
                                )
                            settingsRepository.saveSetting(
                                AppSetting.APP_UPDATE_REQUIRED,
                                true.toString()
                            )
                        }

                        comparisonResult == 0 -> {
                            _updateState.value = UpdateState.UpToDate
                            settingsRepository.saveSetting(
                                AppSetting.APP_UPDATE_REQUIRED,
                                false.toString()
                            )
                        }

                        else -> {
                            _updateState.value = UpdateState.UpToDate
                            settingsRepository.saveSetting(
                                AppSetting.APP_UPDATE_REQUIRED,
                                false.toString()
                            )
                        }
                    }
                } ?: run { 
                    // API returned empty response, fallback to local check
                    checkForUpdatesLocally()
                }
            } else {
                // API call failed, fallback to local check
                checkForUpdatesLocally()
            }
        } catch (e: Exception) {
            // Network or other exception, fallback to local check
            Log.w(TAG, "API check failed: ${e.message}, falling back to local check")
            checkForUpdatesLocally()
        }
    }

    private suspend fun checkForUpdatesLocally() {
        try {
            // Check if we have a stored update requirement
            val isUpdateRequired = settingsRepository.getSetting(AppSetting.APP_UPDATE_REQUIRED).toBoolean()
            
            if (isUpdateRequired) {
                // Show update required based on stored setting
                _updateState.value = UpdateState.UpdateRequired(
                    apkUrl = "", // No URL available locally
                    changelog = "A new version is available. Please connect to the internet to download the update.",
                    isMandatory = true,
                    versionCode = "Latest" // Generic version since we don't have the actual version
                )
                Log.d(TAG, "Local check: Update required (based on stored setting)")
            } else {
                // No update required based on stored setting
                _updateState.value = UpdateState.UpToDate
                Log.d(TAG, "Local check: No update required (based on stored setting)")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Local update check failed: ${e.message}")
            _updateState.value = UpdateState.Error("Failed to check for updates locally")
        }
    }

    private fun compareVersionStrings(currentVersion: String, latestVersion: String): Int {
        // Split versions by '.' (dot) to get components like major, minor, patch
        val currentVersionParts = currentVersion.split(".")
        val latestVersionParts = latestVersion.split(".")

        // Compare each part numerically (major, minor, patch)
        val length = maxOf(currentVersionParts.size, latestVersionParts.size)
        for (i in 0 until length) {
            val current = currentVersionParts.getOrElse(i) { "0" }.toInt()
            val latest = latestVersionParts.getOrElse(i) { "0" }.toInt()

            // Compare parts
            if (current > latest) return 1
            if (current < latest) return -1
        }

        return 0
    }

    override fun downloadAndInstall(apkUrl: String) {
        if (!hasInstallPermission(context)) {
            Log.d(TAG, "You do not have permissions to install from unknown sources")
            requestInstallPermission(context)
            return
        }

        deleteOldApk(context)

        _updateState.value = UpdateState.Downloading
        Log.d("App Update", "Updating app from URL: $apkUrl")
        val request = DownloadManager.Request(Uri.parse(apkUrl))
            .setTitle("Downloading Update")
            .setDescription("Please wait...")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
            .setDestinationInExternalFilesDir(
                context,
                Environment.DIRECTORY_DOWNLOADS,
                "app_update.apk"
            )

        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val downloadId = manager.enqueue(request)

        trackDownloadProgress(manager, downloadId)
    }

    override fun hideInstallDialog(time: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            _updateState.value = UpdateState.UpToDate
            delay(time)

            val isUpdateRequired =
                settingsRepository.getSetting(AppSetting.APP_UPDATE_REQUIRED).toBoolean()
            if (isUpdateRequired) {
                try {
                    val latestVersion = apiService.getLatestAppVersion().body()?.data
                    if (latestVersion != null) {
                        _updateState.value = UpdateState.UpdateRequired(
                            latestVersion.apkUrl,
                            latestVersion.changelog,
                            latestVersion.isMandatory,
                            latestVersion.versionCode
                        )
                    } else {
                        // API returned empty response, fallback to local check
                        checkForUpdatesLocally()
                    }
                } catch (e: Exception) {
                    // API call failed, fallback to local check
                    Log.w(TAG, "API check failed in hideInstallDialog: ${e.message}, falling back to local check")
                    checkForUpdatesLocally()
                }
            }
        }
    }

    private fun installApk() {
        Log.d("DownloadHelper", "Preparing to install apk file...")
        val apkFile =
            File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "app_update.apk")

        if (!apkFile.exists()) {
            Log.e("DownloadHelper", "APK file not found!")
            return
        }

        val apkUri = FileProvider.getUriForFile(context, "${context.packageName}.provider", apkFile)

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)

        CoroutineScope(Dispatchers.IO).launch {
            settingsRepository.saveSetting(AppSetting.APP_UPDATE_REQUIRED, false.toString())
        }
    }

    private fun hasInstallPermission(context: Context): Boolean {
        return context.packageManager.canRequestPackageInstalls()
    }

    private fun requestInstallPermission(context: Context) {
        if (!hasInstallPermission(context)) {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private fun deleteOldApk(context: Context) {
        val apkFile =
            File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "app_update.apk")
        if (apkFile.exists()) {
            apkFile.delete()
            Log.d("App Update", "Old APK deleted")
        }
    }

    private fun trackDownloadProgress(manager: DownloadManager, downloadId: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            val query = DownloadManager.Query().setFilterById(downloadId)

            while (true) {
                delay(1000)
                val cursor = manager.query(query)
                if (cursor.moveToFirst()) {
                    val status =
                        cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))

                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        _updateState.value =
                            UpdateState.UpToDate
                        installApk()
                        break
                    }
                }
                cursor.close()
            }
        }
    }
}
