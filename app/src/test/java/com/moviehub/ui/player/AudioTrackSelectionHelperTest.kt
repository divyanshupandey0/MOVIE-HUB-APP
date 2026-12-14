package com.moviehub.ui.player

import org.junit.Assert.assertEquals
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
    fun `no verified language metadata falls back to null (default)`() {
        val tracks = listOf(track("und", null, "und"))
        val picked = AudioTrackSelectionHelper.pickPreferredAudioTrack(tracks, null, "ko")
        assertNull(picked)
    }
}
