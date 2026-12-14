package com.moviehub.data.update

import kotlinx.serialization.Serializable

@Serializable
data class UpdateManifest(
    val appName: String = "MOVIE HUB",
    val packageName: String = "com.moviehub",
    val versionName: String = "",
    val versionCode: Int = 0,
    val minimumSupportedVersionCode: Int = 1,
    val latestReleaseUrl: String = "https://github.com/divyanshupandey0/MOVIE-HUB-APP/releases/latest",
    val apkDownloadUrl: String = "",
    val apkFileName: String = "",
    val apkSize: Long = 0L,
    val sha256: String = "",
    val releaseDate: String = "",
    val releaseNotes: List<String> = emptyList(),
    val isUpdateAvailable: Boolean = false,
    val isForceUpdate: Boolean = false,
    val minimumSdkVersion: Int = 26
)

sealed interface UpdateCheckResult {
    data object Idle : UpdateCheckResult
    data object Checking : UpdateCheckResult
    data class UpToDate(val currentVersion: String, val currentCode: Int, val checkedAtMs: Long) : UpdateCheckResult
    data class UpdateAvailable(
        val manifest: UpdateManifest,
        val currentVersion: String,
        val currentCode: Int,
        val isMandatory: Boolean,
        val checkedAtMs: Long
    ) : UpdateCheckResult
    data class Error(val message: String, val checkedAtMs: Long) : UpdateCheckResult
}

sealed interface ApkDownloadState {
    data object Idle : ApkDownloadState
    data class Downloading(val progressPercent: Int, val downloadedBytes: Long, val totalBytes: Long) : ApkDownloadState
    data class Verifying(val fileName: String) : ApkDownloadState
    data class ReadyToInstall(val filePath: String) : ApkDownloadState
    data class Error(val message: String) : ApkDownloadState
}
