package com.moviehub.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class AudioTrackSelectionHelperTest {

    private fun track(id: String, lang: String?, iso: String = lang ?: "und") = AudioTrackOption(
        id = id,
        label = lang ?: "Default",
        language = lang,
        isoCode = iso,
        displayName = lang ?: "Default",
        isSelected = false,
        trackIndex = 0,
        groupIndex = 0,
        isAuto = false
    )

    @Test
    fun `Hindi + English + Korean selects Hindi`() {
        val tracks = listOf(track("en", "en"), track("ko", "ko"), track("hi", "hi-IN"))
        val picked = AudioTrackSelectionHelper.pickPreferredAudioTrack(tracks, null, "ko")
        assertEquals("hi", picked?.id)
    }

    @Test
    fun `Korean without Hindi selects Korean original`() {
        val tracks = listOf(track("en", "en"), track("ko", "kor"))
        val picked = AudioTrackSelectionHelper.pickPreferredAudioTrack(tracks, null, "ko")
        assertEquals("ko", picked?.id)
    }

    @Test
    fun `Japanese without Hindi selects Japanese original`() {
        val tracks = listOf(track("en", "en"), track("ja", "jpn"))
        val picked = AudioTrackSelectionHelper.pickPreferredAudioTrack(tracks, null, "ja")
        assertEquals("ja", picked?.id)
    }

    @Test
    fun `manual user selection is preserved`() {
        val tracks = listOf(track("hi", "hi"), track("en", "eng"))
        val picked = AudioTrackSelectionHelper.pickPreferredAudioTrack(tracks, "en", "hi")
        assertEquals("en", picked?.id)
    }

    @Test
    fun `Hindi track with und language metadata but Hindi, bracket hi, or HIN label is selected`() {
        val t1 = listOf(track("en", "en"), AudioTrackOption("hi_und", "Hindi", "und", "und", "Hindi", false, 1, 0, false))
        assertEquals("hi_und", AudioTrackSelectionHelper.pickPreferredAudioTrack(t1, null, "en")?.id)

        val t2 = listOf(track("en", "en"), AudioTrackOption("hi_br", "[hi]", "und", "und", "[hi]", false, 1, 0, false))
        assertEquals("hi_br", AudioTrackSelectionHelper.pickPreferredAudioTrack(t2, null, "en")?.id)

        val t3 = listOf(track("en", "en"), AudioTrackOption("hi_hin", "HIN", "und", "und", "HIN", false, 1, 0, false))
        assertEquals("hi_hin", AudioTrackSelectionHelper.pickPreferredAudioTrack(t3, null, "en")?.id)

        val t4 = listOf(track("en", "en"), AudioTrackOption("hi_india", "Hindi (India)", "hin-IN", "hin-IN", "Hindi (India)", false, 1, 0, false))
        assertEquals("hi_india", AudioTrackSelectionHelper.pickPreferredAudioTrack(t4, null, "en")?.id)
    }

    @Test
    fun `Dual Audio and Multi Language labels alone are not treated as Hindi`() {
        assertFalse(AudioTrackSelectionHelper.isHindi("und", "und", "Dual Audio"))
        assertFalse(AudioTrackSelectionHelper.isHindi("und", "und", "Multi Language"))
    }

    @Test
    fun `no verified language metadata falls back to null (default)`() {
        val tracks = listOf(track("und", null, "und"))
        val picked = AudioTrackSelectionHelper.pickPreferredAudioTrack(tracks, null, "ko")
        assertNull(picked)
    }
}
