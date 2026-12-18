package com.moviehub.data.update

import android.os.Build

object UpdateChecker {

    const val EXPECTED_PACKAGE = "com.moviehub"

    fun compareVersions(v1: String, v2: String): Int {
        val p1 = v1.trim().removePrefix("v").removePrefix("V").split(".").map { it.toIntOrNull() ?: 0 }
        val p2 = v2.trim().removePrefix("v").removePrefix("V").split(".").map { it.toIntOrNull() ?: 0 }
        val len = maxOf(p1.size, p2.size)
        for (i in 0 until len) {
            val a = p1.getOrElse(i) { 0 }
            val b = p2.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }
        return 0
    }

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
        if (manifest.versionName.isBlank()) {
            return UpdateCheckResult.Error("Invalid manifest version metadata", checkedAtMs)
        }
        if (manifest.minimumSdkVersion > deviceSdkInt) {
            return UpdateCheckResult.UpToDate(installedVersionName, installedVersionCode, checkedAtMs)
        }

        val isNewer = if (manifest.versionCode > 0) {
            manifest.versionCode > installedVersionCode
        } else {
            compareVersions(manifest.versionName, installedVersionName) > 0
        }

        if (!manifest.isUpdateAvailable || !isNewer) {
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
