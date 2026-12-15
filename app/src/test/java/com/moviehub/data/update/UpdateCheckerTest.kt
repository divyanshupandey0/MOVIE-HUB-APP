package com.moviehub.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    private fun baseManifest(
        versionCode: Int = 2,
        versionName: String = "1.0.1",
        packageName: String = "com.moviehub",
        isUpdateAvailable: Boolean = true,
        isForceUpdate: Boolean = false,
        minimumSupportedVersionCode: Int = 1,
        apkDownloadUrl: String = "https://github.com/divyanshupandey0/MOVIE-HUB-APP/releases/download/v1.0.1/MOVIE-HUB-v1.0.1.apk",
        minimumSdkVersion: Int = 26
    ) = UpdateManifest(
        versionName = versionName,
        versionCode = versionCode,
        packageName = packageName,
        isUpdateAvailable = isUpdateAvailable,
        isForceUpdate = isForceUpdate,
        minimumSupportedVersionCode = minimumSupportedVersionCode,
        apkDownloadUrl = apkDownloadUrl,
        minimumSdkVersion = minimumSdkVersion
    )

    @Test
    fun `no update when remote versionCode equals installed`() {
        val result = UpdateChecker.evaluate(baseManifest(versionCode = 1, versionName = "1.0.0"), "1.0.0", 1, 34)
        assertTrue(result is UpdateCheckResult.UpToDate)
    }

    @Test
    fun `optional update when remote versionCode is greater`() {
        val result = UpdateChecker.evaluate(baseManifest(versionCode = 2), "1.0.0", 1, 34)
        assertTrue(result is UpdateCheckResult.UpdateAvailable)
        assertFalse((result as UpdateCheckResult.UpdateAvailable).isMandatory)
    }

    @Test
    fun `mandatory update when isForceUpdate is true`() {
        val result = UpdateChecker.evaluate(baseManifest(versionCode = 2, isForceUpdate = true), "1.0.0", 1, 34)
        assertTrue(result is UpdateCheckResult.UpdateAvailable)
        assertTrue((result as UpdateCheckResult.UpdateAvailable).isMandatory)
    }

    @Test
    fun `error when packageName mismatches`() {
        val result = UpdateChecker.evaluate(baseManifest(packageName = "com.other.app"), "1.0.0", 1, 34)
        assertTrue(result is UpdateCheckResult.Error)
    }

    @Test
    fun `error when download URL is not HTTPS`() {
        val result = UpdateChecker.evaluate(baseManifest(apkDownloadUrl = "http://example.com/app.apk"), "1.0.0", 1, 34)
        assertTrue(result is UpdateCheckResult.Error)
    }
}
