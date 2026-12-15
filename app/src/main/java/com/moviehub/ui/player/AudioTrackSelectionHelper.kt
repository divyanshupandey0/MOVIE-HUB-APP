package com.moviehub.ui.player

/**
 * Deterministic audio-track priority helper:
 * 1. Explicit manual user selection (if set for the session)
 * 2. Hindi (hi / hin / hi-IN)
 * 3. Original language of the movie/episode (ISO-639 normalized)
 * 4. Source default (returns null)
 */
object AudioTrackSelectionHelper {

    fun normalizeIso639(code: String?): String? {
        val raw = code?.trim()?.lowercase()?.replace('_', '-')?.takeIf { it.isNotBlank() && it != "und" }
            ?: return null
        val base = raw.substringBefore('-')
        return when (base) {
            "hi", "hin", "hindi" -> "hi"
            "en", "eng", "english" -> "en"
            "ko", "kor", "korean" -> "ko"
            "ja", "jpn", "japanese" -> "ja"
            "es", "spa", "spanish" -> "es"
            "fr", "fra", "fre", "french" -> "fr"
            else -> base
        }
    }

    fun isHindi(language: String?, isoCode: String?, label: String? = null): Boolean {
        return normalizeIso639(language) == "hi" ||
            normalizeIso639(isoCode) == "hi" ||
            (label?.contains("hindi", ignoreCase = true) == true)
    }

    fun matchesLanguage(track: AudioTrackOption, targetIso: String): Boolean {
        val normTarget = normalizeIso639(targetIso) ?: return false
        return normalizeIso639(track.language) == normTarget ||
            normalizeIso639(track.isoCode) == normTarget
    }

    fun pickPreferredAudioTrack(
        tracks: List<AudioTrackOption>,
        userPreferredLanguage: String?,
        originalLanguage: String?
    ): AudioTrackOption? {
        val candidates = tracks.filter { !it.isAuto }
        if (candidates.isEmpty()) return null

        if (!userPreferredLanguage.isNullOrBlank()) {
            candidates.firstOrNull { matchesLanguage(it, userPreferredLanguage) }?.let { return it }
        }

        candidates.firstOrNull { isHindi(it.language, it.isoCode, it.label) }?.let { return it }

        if (!originalLanguage.isNullOrBlank()) {
            candidates.firstOrNull { matchesLanguage(it, originalLanguage) }?.let { return it }
        }

        return null
    }
}
