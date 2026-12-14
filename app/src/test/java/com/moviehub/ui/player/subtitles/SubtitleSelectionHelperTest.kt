package com.moviehub.ui.player.subtitles

import com.moviehub.ui.player.SubtitleOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubtitleSelectionHelperTest {

    @Test
    fun `pickPreferredAutoSubtitle prioritizes English over Arabic`() {
        val options = listOf(
            SubtitleOption("off", "Off"),
            SubtitleOption("sub_1", "Arabic", language = "ar", url = "https://example.com/ar.vtt"),
            SubtitleOption("sub_2", "English", language = "en", url = "https://example.com/en.vtt")
        )
        val picked = SubtitleSelectionHelper.pickPreferredAutoSubtitle(options)
        assertEquals("sub_2", picked?.id)
    }

    @Test
    fun `pickPreferredAutoSubtitle never selects Arabic when English is unavailable`() {
        val options = listOf(
            SubtitleOption("off", "Off"),
            SubtitleOption("sub_1", "Arabic", language = "ara", url = "https://example.com/ar.vtt")
        )
        val picked = SubtitleSelectionHelper.pickPreferredAutoSubtitle(options)
        assertNull(picked)
    }

    @Test
    fun `pickPreferredAutoSubtitle skips auto-generated captions`() {
        val options = listOf(
            SubtitleOption("off", "Off"),
            SubtitleOption("sub_1", "English (auto-generated)", language = "en", url = "https://example.com/auto.vtt"),
            SubtitleOption("sub_2", "Spanish", language = "es", url = "https://example.com/es.vtt")
        )
        val picked = SubtitleSelectionHelper.pickPreferredAutoSubtitle(options)
        assertEquals("sub_2", picked?.id)
    }

    @Test
    fun `shouldAutoSelectStreamedSubtitle upgrades to English unless user manually selected`() {
        val off = SubtitleOption("off", "Off")
        val arabic = SubtitleOption("sub_1", "Arabic", language = "ar", url = "https://example.com/ar.vtt")
        val english = SubtitleOption("sub_2", "English", language = "eng", url = "https://example.com/en.vtt")

        assertFalse(SubtitleSelectionHelper.shouldAutoSelectStreamedSubtitle(off, arabic, userManuallySelected = false))
        assertTrue(SubtitleSelectionHelper.shouldAutoSelectStreamedSubtitle(off, english, userManuallySelected = false))
        assertFalse(SubtitleSelectionHelper.shouldAutoSelectStreamedSubtitle(off, english, userManuallySelected = true))
    }
}
