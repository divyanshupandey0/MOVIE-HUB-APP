package com.moviehub.data.update

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

class ApkDownloadManager(
    private val context: Context,
    private val client: OkHttpClient = defaultClient()
) {
    suspend fun downloadAndVerify(
        manifest: UpdateManifest,
        onState: (ApkDownloadState) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val fileName = manifest.apkFileName.ifBlank { "MovieHub-${manifest.versionName}.apk" }
        val targetFile = File(updatesDir, fileName)
        val tempFile = File(updatesDir, "$fileName.part")

        try {
            if (!manifest.apkDownloadUrl.startsWith("https://", ignoreCase = true)) {
                throw IllegalArgumentException("APK URL must use HTTPS")
            }

            onState(ApkDownloadState.Downloading(0, 0L, manifest.apkSize))

            val request = Request.Builder().url(manifest.apkDownloadUrl).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Download failed (HTTP ${response.code})")
                }
                val body = response.body ?: throw IllegalStateException("Empty download body")
                val totalBytes = body.contentLength().takeIf { it > 0 } ?: manifest.apkSize
                var downloaded = 0L
                var lastProgress = -1

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val pct = if (totalBytes > 0) ((downloaded * 100) / totalBytes).toInt().coerceIn(0, 100) else 0
                            if (pct != lastProgress) {
                                lastProgress = pct
                                onState(ApkDownloadState.Downloading(pct, downloaded, totalBytes))
                            }
                        }
                    }
                }
            }

            onState(ApkDownloadState.Verifying(fileName))

            if (manifest.sha256.isNotBlank()) {
                val actualHash = computeSha256(tempFile)
                if (!actualHash.equals(manifest.sha256.trim(), ignoreCase = true)) {
                    tempFile.delete()
                    throw SecurityException("APK SHA-256 checksum mismatch")
                }
            }

            verifyApkPackage(tempFile, manifest.versionCode)

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            onState(ApkDownloadState.ReadyToInstall(targetFile.absolutePath))
            Result.success(targetFile)
        } catch (t: Throwable) {
            tempFile.delete()
            val msg = t.message ?: "APK download failed"
            onState(ApkDownloadState.Error(msg))
            Result.failure(t)
        }
    }

    private fun verifyApkPackage(apkFile: File, expectedVersionCode: Int) {
        val pm = context.packageManager
        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(apkFile.absolutePath, 0)
        } ?: throw SecurityException("Invalid or corrupted APK archive")

        if (pkgInfo.packageName != UpdateChecker.EXPECTED_PACKAGE) {
            throw SecurityException("APK package mismatch: ${pkgInfo.packageName}")
        }
        val apkVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pkgInfo.longVersionCode.toInt()
        } else {
            @Suppress("DEPRECATION")
            pkgInfo.versionCode
        }
        val installedCode = runCatching {
            val installed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) installed.longVersionCode.toInt()
            else @Suppress("DEPRECATION") installed.versionCode
        }.getOrDefault(0)

        if (expectedVersionCode > 0 && apkVersionCode != expectedVersionCode) {
            throw SecurityException("APK versionCode mismatch: expected $expectedVersionCode, got $apkVersionCode")
        }
        if (apkVersionCode <= installedCode) {
            throw SecurityException("Downloaded APK version ($apkVersionCode) is not newer than installed ($installedCode)")
        }
    }

    private fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    companion object {
        private fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }
}
