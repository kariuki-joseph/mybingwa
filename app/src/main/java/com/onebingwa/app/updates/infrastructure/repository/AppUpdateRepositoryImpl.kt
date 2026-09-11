package com.onebingwa.app.updates.infrastructure.repository

import android.content.Context
import android.content.Intent
import android.os.Environment
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.updates.domain.enums.UpdateState
import com.onebingwa.app.updates.domain.repository.AppUpdateRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.domain.utils.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.UnknownHostException
import javax.inject.Inject
import kotlin.coroutines.coroutineContext

private const val TAG = "AppUpdateRepositoryImpl"

class AppUpdateRepositoryImpl @Inject constructor(
    private val context: Context,
    private val apiService: ApiService,
    private val settingsRepository: SettingsRepository,
) : AppUpdateRepository {
    private val currentAppVersion = Constants.APP_VERSION
    private val okHttpClient = OkHttpClient()

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Loading)
    override val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()


    override suspend fun checkForUpdates() {
        _updateState.value = UpdateState.Loading
        try {
            val response = apiService.getLatestAppVersion()
            if (response.isSuccessful) {
                response.body()?.data?.let { latestVersion ->
                    val comparison =
                        compareVersionStrings(currentAppVersion, latestVersion.versionCode)
                    when {
                        comparison < 0 -> {
                            _updateState.value = UpdateState.UpdateRequired(
                                latestVersion.apkUrl,
                                latestVersion.changelog,
                                latestVersion.isMandatory,
                                latestVersion.versionCode
                            )
                            settingsRepository.saveSetting(AppSetting.APP_UPDATE_REQUIRED, "true")
                        }

                        else -> {
                            _updateState.value = UpdateState.UpToDate
                            settingsRepository.saveSetting(AppSetting.APP_UPDATE_REQUIRED, "false")
                        }
                    }
                } ?: run { _updateState.value = UpdateState.Error("Empty response") }
            } else {
                _updateState.value = UpdateState.Error("Failed to fetch update info")
            }
        } catch (e: Exception) {
            _updateState.value = UpdateState.Error(e.message ?: "Unknown error")
        }
    }

    private suspend fun checkForUpdatesLocally() {
        try {
            val isUpdateRequired =
                settingsRepository.getSetting(AppSetting.APP_UPDATE_REQUIRED).toBoolean()

            if (isUpdateRequired) {
                _updateState.value = UpdateState.UpdateRequired(
                    apkUrl = "",
                    changelog = "A new version is available. Please connect to the internet to download the update.",
                    isMandatory = true,
                    versionCode = "Latest"
                )
                Log.d(TAG, "Local check: Update required (based on stored setting)")
            } else {
                _updateState.value = UpdateState.UpToDate
                Log.d(TAG, "Local check: No update required (based on stored setting)")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Local update check failed: ${e.message}")
            _updateState.value = UpdateState.Error("Failed to check for updates locally")
        }
    }

    private fun compareVersionStrings(currentVersion: String, latestVersion: String): Int {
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
        if (!context.packageManager.canRequestPackageInstalls()) {
            requestInstallPermission()
            return
        }

        deleteOldApk()
        _updateState.value = UpdateState.Downloading(0)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                downloadApkWithProgress(apkUrl)
                _updateState.value = UpdateState.Installing
                installApk()
            } catch (_: UnknownHostException) {
                _updateState.value =
                    UpdateState.Error("No internet connection. Please check your connection and try again.")
            } catch (e: Exception) {
                _updateState.value = UpdateState.Error(e.message ?: "Download failed")
            }
        }
    }


    private suspend fun downloadApkWithProgress(apkUrl: String) {
        val request = Request.Builder().url(apkUrl).build()
        val response = okHttpClient.newCall(request).execute()

        if (!response.isSuccessful) throw Exception("Server returned ${response.code}")

        val body = response.body

        val apkFile =
            File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "app_update.apk")

        body.byteStream().use { input ->
            apkFile.outputStream().use { output ->
                val buffer = ByteArray(8 * 1024)
                var bytesRead: Int
                var totalRead = 0L
                val contentLength = body.contentLength()

                while (input.read(buffer)
                        .also { bytesRead = it } != -1 && currentCoroutineContext().isActive
                ) {
                    output.write(buffer, 0, bytesRead)
                    totalRead += bytesRead

                    val progress =
                        if (contentLength > 0) (100 * totalRead / contentLength).toInt() else 0
                    _updateState.value = UpdateState.Downloading(progress)
                }

                output.flush()
            }
        }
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
                        checkForUpdatesLocally()
                    }
                } catch (e: Exception) {
                    Log.w(
                        TAG,
                        "API check failed in hideInstallDialog: ${e.message}, falling back to local check"
                    )
                    checkForUpdatesLocally()
                }
            }
        }
    }

    private fun installApk() {
        val apkFile =
            File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "app_update.apk")
        if (!apkFile.exists()) return

        val apkUri = FileProvider.getUriForFile(context, "${context.packageName}.provider", apkFile)
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)

        CoroutineScope(Dispatchers.IO).launch {
            settingsRepository.saveSetting(AppSetting.APP_UPDATE_REQUIRED, "false")
        }
    }

    private fun requestInstallPermission() {
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
            data = "package:${context.packageName}".toUri()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun deleteOldApk() {
        val apkFile =
            File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "app_update.apk")
        if (apkFile.exists()) {
            apkFile.delete()
            Log.d("App Update", "Old APK deleted")
        }
    }

}
