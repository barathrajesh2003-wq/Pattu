package com.example

import com.example.data.model.LanguageCategory
import com.example.data.model.Track
import com.example.ui.components.formatDurationMs
import com.example.ui.components.formatFileSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `formatDurationMs formats minutes and seconds`() {
        assertEquals("0:30", formatDurationMs(30_000L))
        assertEquals("3:05", formatDurationMs(185_000L))
    }

    @Test
    fun `formatFileSize formats kilobytes and megabytes`() {
        assertEquals("512 KB", formatFileSize(512L * 1024L))
        assertEquals("2.0 MB", formatFileSize(2L * 1024L * 1024L))
    }

    @Test
    fun `language categories include global and regional languages`() {
        val ids = LanguageCategory.entries.map { it.id }
        assertTrue(ids.contains("tamil"))
        assertTrue(ids.contains("hindi"))
        assertTrue(ids.contains("english"))
        assertTrue(ids.contains("telugu"))
        assertTrue(ids.contains("malayalam"))
    }

    @Test
    fun `track with missing local file reports invalid local audio`() {
        val track = Track(
            id = "t1",
            title = "Test",
            artist = "Artist",
            album = "Album",
            genre = "Pop",
            language = "Tamil",
            artworkUrl = "",
            streamUrl = "https://example.com/a.m4a",
            durationMs = 30_000L,
            localAudioPath = "/nonexistent/path/audio.m4a",
            isDownloaded = true
        )
        assertFalse(track.hasValidLocalAudio)
    }
}
