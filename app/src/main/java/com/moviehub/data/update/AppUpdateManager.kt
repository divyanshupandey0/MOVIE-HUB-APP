package com.moviehub.data.update

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class AppUpdateManager private constructor(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val manifestRepo = UpdateManifestRepository()
    private val downloadManager = ApkDownloadManager(context)

    private val _updateState = MutableStateFlow<UpdateCheckResult>(UpdateCheckResult.Idle)
    val updateState: StateFlow<UpdateCheckResult> = _updateState.asStateFlow()

    private val _downloadState = MutableStateFlow<ApkDownloadState>(ApkDownloadState.Idle)
    val downloadState: StateFlow<ApkDownloadState> = _downloadState.asStateFlow()

    private val _dialogDismissedThisSession = MutableStateFlow(false)
    val dialogDismissedThisSession: StateFlow<Boolean> = _dialogDismissedThisSession.asStateFlow()

    fun getInstalledVersionInfo(): Pair<String, Int> {
        return try {
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            val name = pkgInfo.versionName ?: "1.0.0"
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode
            }
            name to code
        } catch (_: Exception) {
            "1.0.0" to 1
        }
    }

    fun checkForUpdates(forceManual: Boolean = false) {
        if (_updateState.value is UpdateCheckResult.Checking) return
        scope.launch {
            _updateState.value = UpdateCheckResult.Checking
            val (verName, verCode) = getInstalledVersionInfo()
            val result = manifestRepo.fetchManifest(forceRefresh = forceManual)
            val now = System.currentTimeMillis()
            _updateState.value = result.fold(
                onSuccess = { manifest ->
                    UpdateChecker.evaluate(manifest, verName, verCode, checkedAtMs = now)
                },
                onFailure = { err ->
                    UpdateCheckResult.Error(err.message ?: "Update check failed", now)
                }
            )
        }
    }

    fun startDownloadAndInstall(manifest: UpdateManifest) {
        if (_downloadState.value is ApkDownloadState.Downloading) return
        scope.launch {
            val res = downloadManager.downloadAndVerify(manifest) { state ->
                _downloadState.value = state
            }
            val file = res.getOrNull() ?: return@launch
            if (ApkInstaller.canRequestPackageInstalls(context)) {
                ApkInstaller.installApk(context, file)
            }
        }
    }

    fun triggerInstall(filePath: String) {
        val file = File(filePath)
        if (!file.exists()) return
        if (ApkInstaller.canRequestPackageInstalls(context)) {
            ApkInstaller.installApk(context, file)
        } else {
            ApkInstaller.openInstallPermissionSettings(context)
        }
    }

    fun dismissForSession() {
        _dialogDismissedThisSession.value = true
    }

    companion object {
        @Volatile
        private var instance: AppUpdateManager? = null

        fun getInstance(context: Context): AppUpdateManager {
            return instance ?: synchronized(this) {
                instance ?: AppUpdateManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
