package com.moviehub.data.update

import android.os.Build

object UpdateChecker {

    const val EXPECTED_PACKAGE = "com.moviehub"

    fun evaluate(
        manifest: UpdateManifest,
        installedVersionName: String,
        installedVersionCode: Int,
        deviceSdkInt: Int = Build.VERSION.SDK_INT,
        checkedAtMs: Long = System.currentTimeMillis()
    ): UpdateCheckResult {
        if (manifest.packageName != EXPECTED_PACKAGE) {
            return UpdateCheckResult.Error("Manifest package mismatch: ${manifest.packageName}", checkedAtMs)
        }
        if (manifest.versionCode <= 0 || manifest.versionName.isBlank()) {
            return UpdateCheckResult.Error("Invalid manifest version metadata", checkedAtMs)
        }
        if (manifest.minimumSdkVersion > deviceSdkInt) {
            return UpdateCheckResult.UpToDate(installedVersionName, installedVersionCode, checkedAtMs)
        }
        if (!manifest.isUpdateAvailable || manifest.versionCode <= installedVersionCode) {
            return UpdateCheckResult.UpToDate(installedVersionName, installedVersionCode, checkedAtMs)
        }
        if (manifest.apkDownloadUrl.isBlank() || !manifest.apkDownloadUrl.startsWith("https://", ignoreCase = true)) {
            return UpdateCheckResult.Error("Invalid or missing HTTPS APK download URL", checkedAtMs)
        }
        val isMandatory = manifest.isForceUpdate || installedVersionCode < manifest.minimumSupportedVersionCode
        return UpdateCheckResult.UpdateAvailable(
            manifest = manifest,
            currentVersion = installedVersionName,
            currentCode = installedVersionCode,
            isMandatory = isMandatory,
            checkedAtMs = checkedAtMs
        )
    }
}
