package com.moviehub.ui.player.subtitles

import com.moviehub.ui.player.SubtitleOption
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class SubtitleSelectionHelperTest {

    @Test
    fun `pickPreferredAutoSubtitle returns null so subtitles are OFF by default`() {
        val options = listOf(
            SubtitleOption("off", "Off"),
            SubtitleOption("sub_1", "Arabic", language = "ar", url = "https://example.com/ar.vtt"),
            SubtitleOption("sub_2", "English", language = "en", url = "https://example.com/en.vtt")
        )
        assertNull(SubtitleSelectionHelper.pickPreferredAutoSubtitle(options))
    }

    @Test
    fun `shouldAutoSelectStreamedSubtitle returns false so captions do not auto-enable`() {
        val off = SubtitleOption("off", "Off")
        val english = SubtitleOption("sub_2", "English", language = "eng", url = "https://example.com/en.vtt")
        assertFalse(SubtitleSelectionHelper.shouldAutoSelectStreamedSubtitle(off, english, userManuallySelected = false))
    }
}
