package com.moviehub.data.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class UpdateManifestRepository(
    private val client: OkHttpClient = defaultClient()
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    @Volatile
    private var cachedManifest: UpdateManifest? = null

    @Volatile
    private var cachedAtMs: Long = 0L

    suspend fun fetchManifest(forceRefresh: Boolean = false): Result<UpdateManifest> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val cached = cachedManifest
        if (!forceRefresh && cached != null && (now - cachedAtMs) < CACHE_TTL_MS) {
            return@withContext Result.success(cached)
        }

        // Always check live GitHub Releases API first so published releases are never masked by a stale manifest.json
        val apiResult = fetchFromReleasesApi()
        val rawResult = fetchFromRawManifest(forceRefresh, now)

        val apiManifest = apiResult.getOrNull()
        val rawManifest = rawResult.getOrNull()

        val chosen = when {
            apiManifest != null && rawManifest != null -> {
                val cmp = UpdateChecker.compareVersions(apiManifest.versionName, rawManifest.versionName)
                if (cmp > 0) {
                    apiManifest
                } else if (cmp == 0 && rawManifest.apkDownloadUrl == apiManifest.apkDownloadUrl) {
                    rawManifest
                } else {
                    apiManifest
                }
            }
            apiManifest != null -> apiManifest
            rawManifest != null -> rawManifest
            else -> null
        }

        if (chosen != null) {
            cachedManifest = chosen
            cachedAtMs = System.currentTimeMillis()
            return@withContext Result.success(chosen)
        }

        val err = apiResult.exceptionOrNull() ?: rawResult.exceptionOrNull()
            ?: IllegalStateException("Failed to check for updates")
        Result.failure(err)
    }

    private suspend fun fetchFromRawManifest(forceRefresh: Boolean, now: Long): Result<UpdateManifest> {
        val manifestUrl = if (forceRefresh) "$MANIFEST_URL?t=$now" else MANIFEST_URL
        var lastError: Throwable? = null
        repeat(MAX_RETRIES) { attempt ->
            try {
                val request = Request.Builder()
                    .url(manifestUrl)
                    .header("Accept", "application/json")
                    .header("Cache-Control", if (forceRefresh) "no-cache" else "max-age=300")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string().orEmpty()
                        if (body.isNotBlank()) {
                            return Result.success(json.decodeFromString(UpdateManifest.serializer(), body))
                        }
                    } else if (response.code == 403 || response.code == 429) {
                        return Result.failure(IllegalStateException("GitHub rate limit reached (HTTP ${response.code})"))
                    }
                    lastError = IllegalStateException("Manifest HTTP ${response.code}")
                }
            } catch (t: Throwable) {
                lastError = t
                if (attempt < MAX_RETRIES - 1) {
                    kotlinx.coroutines.delay(500L * (attempt + 1))
                }
            }
        }
        return Result.failure(lastError ?: IllegalStateException("Failed to fetch update manifest"))
    }

    private fun fetchFromReleasesApi(): Result<UpdateManifest> {
        return try {
            val request = Request.Builder()
                .url(LATEST_RELEASE_API_URL)
                .header("Accept", "application/vnd.github+json")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.code == 403 || response.code == 429) {
                    return Result.failure(IllegalStateException("GitHub API rate limit reached (HTTP ${response.code})"))
                }
                if (response.code == 404) {
                    return Result.failure(IllegalStateException("No published release found on GitHub"))
                }
                if (!response.isSuccessful) {
                    return Result.failure(IllegalStateException("GitHub Releases API HTTP ${response.code}"))
                }
                val body = response.body?.string().orEmpty()
                val root = json.parseToJsonElement(body).jsonObject
                if (root["draft"]?.jsonPrimitive?.booleanOrNull == true ||
                    root["prerelease"]?.jsonPrimitive?.booleanOrNull == true
                ) {
                    return Result.failure(IllegalStateException("Latest release is not a stable release"))
                }
                val tag = root["tag_name"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                val versionName = tag.removePrefix("v").removePrefix("V")
                val releaseNotesText = root["body"]?.jsonPrimitive?.contentOrNull.orEmpty()
                val notes = releaseNotesText.lines()
                    .map { it.trim().removePrefix("- ").removePrefix("* ") }
                    .filter { it.isNotBlank() }
                    .take(8)

                val apkAssets = root["assets"]?.jsonArray
                    ?.mapNotNull { runCatching { it.jsonObject }.getOrNull() }
                    ?.filter { asset ->
                        asset["name"]?.jsonPrimitive?.contentOrNull?.endsWith(".apk", ignoreCase = true) == true
                    }.orEmpty()

                val apkAsset = apkAssets.firstOrNull { asset ->
                    val name = asset["name"]?.jsonPrimitive?.contentOrNull.orEmpty().lowercase()
                    !name.contains("arm64") && !name.contains("armeabi") && !name.contains("x86")
                } ?: apkAssets.firstOrNull()
                    ?: return Result.failure(IllegalStateException("No APK asset in latest release"))

                val apkUrl = apkAsset["browser_download_url"]?.jsonPrimitive?.contentOrNull.orEmpty()
                val apkName = apkAsset["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
                val apkSize = apkAsset["size"]?.jsonPrimitive?.longOrNull ?: 0L

                Result.success(
                    UpdateManifest(
                        appName = "MOVIE HUB",
                        packageName = UpdateChecker.EXPECTED_PACKAGE,
                        versionName = versionName,
                        versionCode = 0,
                        apkDownloadUrl = apkUrl,
                        apkFileName = apkName,
                        apkSize = apkSize,
                        sha256 = "",
                        releaseNotes = notes,
                        isUpdateAvailable = versionName.isNotBlank() && apkUrl.isNotBlank(),
                        isForceUpdate = false,
                        minimumSdkVersion = 26
                    )
                )
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    companion object {
        const val MANIFEST_URL =
            "https://raw.githubusercontent.com/divyanshupandey0/MOVIE-HUB-APP/main/update/manifest.json"
        const val LATEST_RELEASE_API_URL =
            "https://api.github.com/repos/divyanshupandey0/MOVIE-HUB-APP/releases/latest"
        private const val CACHE_TTL_MS = 5 * 60 * 1000L
        private const val MAX_RETRIES = 2

        private fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }
}
