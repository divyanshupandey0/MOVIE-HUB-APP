package com.moviehub.data.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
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

        var lastError: Throwable? = null
        repeat(MAX_RETRIES) { attempt ->
            try {
                val request = Request.Builder()
                    .url(MANIFEST_URL)
                    .header("Accept", "application/json")
                    .header("Cache-Control", if (forceRefresh) "no-cache" else "max-age=300")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        val code = response.code
                        if (code == 403 || code == 429) {
                            return@withContext Result.failure(IllegalStateException("GitHub rate limit reached (HTTP $code)"))
                        }
                        if (code == 404) {
                            return@withContext Result.failure(IllegalStateException("Update manifest not found (HTTP 404)"))
                        }
                        throw IllegalStateException("HTTP $code")
                    }
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) throw IllegalStateException("Empty manifest response")
                    val manifest = json.decodeFromString(UpdateManifest.serializer(), body)
                    cachedManifest = manifest
                    cachedAtMs = System.currentTimeMillis()
                    return@withContext Result.success(manifest)
                }
            } catch (t: Throwable) {
                lastError = t
                if (attempt < MAX_RETRIES - 1) {
                    kotlinx.coroutines.delay(500L * (attempt + 1))
                }
            }
        }
        Result.failure(lastError ?: IllegalStateException("Failed to fetch update manifest"))
    }

    companion object {
        const val MANIFEST_URL =
            "https://raw.githubusercontent.com/divyanshupandey0/MOVIE-HUB-APP/main/update/manifest.json"
        private const val CACHE_TTL_MS = 30 * 60 * 1000L
        private const val MAX_RETRIES = 2

        private fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }
}
