package com.onat.plailist

import com.onat.plailist.model.Playlist
import com.onat.plailist.model.PlaylistCriteria
import com.onat.plailist.model.PlaylistGenre
import com.onat.plailist.model.PlaylistItem
import com.onat.plailist.model.PlaylistMood
import com.onat.plailist.model.PlaylistPromptBuilder
import com.onat.plailist.model.PlaylistSong
import com.onat.plailist.model.TempoRange
import com.onat.plailist.model.VarianceTier
import com.onat.plailist.model.YouTubeVideo
import com.onat.plailist.service.YouTubeRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistCriteriaTest {

    @Test
    fun playlistItem_equalityIsCaseInsensitiveAndTrimmed() {
        val item1 = PlaylistItem(artist = "M83 ", song = " Midnight City", album = "Hurry Up")
        val item2 = PlaylistItem(artist = "m83", song = "midnight city", album = "Other Album")
        assertEquals(item1, item2)
        assertEquals(item1.id, item2.id)
    }

    @Test
    fun toggleGenre_filtersAvailableSubgenresAndRetainsMinimumOneGenre() {
        var criteria = PlaylistCriteria(
            genres = setOf(PlaylistGenre.ELECTRONIC, PlaylistGenre.INDIE),
            subgenres = setOf("Synthwave", "Dream Pop")
        )
        assertTrue(criteria.availableSubgenres.contains("Synthwave"))
        assertTrue(criteria.availableSubgenres.contains("Dream Pop"))

        // Removing INDIE should prune "Dream Pop" from selected subgenres
        criteria = criteria.toggleGenre(PlaylistGenre.INDIE)
        assertFalse(criteria.genres.contains(PlaylistGenre.INDIE))
        assertFalse(criteria.subgenres.contains("Dream Pop"))
        assertTrue(criteria.subgenres.contains("Synthwave"))

        // Cannot remove the last remaining genre
        criteria = criteria.toggleGenre(PlaylistGenre.ELECTRONIC)
        assertTrue(criteria.genres.contains(PlaylistGenre.ELECTRONIC))
    }

    @Test
    fun varianceTier_mapsCorrectlyAcrossSliderRange() {
        assertEquals(VarianceTier.CHART_HITS, PlaylistCriteria(variance = 0.20f).varianceTier)
        assertEquals(VarianceTier.BALANCED, PlaylistCriteria(variance = 0.50f).varianceTier)
        assertEquals(VarianceTier.DEEP_CUTS, PlaylistCriteria(variance = 0.85f).varianceTier)
    }

    @Test
    fun tempoRange_fromBpmMapsCorrectly() {
        assertEquals(TempoRange.DOWNTEMPO, TempoRange.fromBpm(78f))
        assertEquals(TempoRange.MID_TEMPO, TempoRange.fromBpm(105f))
        assertEquals(TempoRange.UPBEAT, TempoRange.fromBpm(122f))
        assertEquals(TempoRange.HIGH_OCTANE, TempoRange.fromBpm(150f))
    }

    @Test
    fun promptBuilder_generatesExpectedSummaryAndPrompt() {
        val criteria = PlaylistCriteria()
        val summary = PlaylistPromptBuilder.buildSummaryLine(criteria)
        assertTrue(summary.contains("Electronic & Indie"))
        assertTrue(summary.contains("122 BPM"))

        val prompt = PlaylistPromptBuilder.buildPrompt(
            criteria = criteria,
            trendingSeeds = listOf("M83 - Midnight City [Top Chart]")
        )
        assertTrue(prompt.contains("Curate a 15-song playlist"))
        assertTrue(prompt.contains("M83 - Midnight City"))
    }

    @Test
    fun youtubeRepository_parsesArtistAndSongCleanly() {
        val (artist, song) = YouTubeRepository.parseArtistAndSong(
            rawTitle = "The Weeknd - Blinding Lights (Official Music Video)",
            fallbackChannel = "TheWeekndVEVO"
        )
        assertEquals("The Weeknd", artist)
        assertEquals("Blinding Lights", song)
    }

    @Test
    fun playlist_buildsYouTubeQueueUrlFromMatchedSongs() {
        val playlist = Playlist(
            title = "Midnight Synthwave",
            prompt = "Synthwave · 122 BPM",
            songs = listOf(
                PlaylistSong(
                    item = PlaylistItem("M83", "Midnight City"),
                    youtubeVideo = YouTubeVideo("dX3k_QDnzHE", "Midnight City", "M83", "")
                ),
                PlaylistSong(
                    item = PlaylistItem("Kavinsky", "Nightcall"),
                    youtubeVideo = YouTubeVideo("MV_3Dpw-BRY", "Nightcall", "Kavinsky", "")
                )
            )
        )
        assertEquals(
            "https://www.youtube.com/watch_videos?video_ids=dX3k_QDnzHE,MV_3Dpw-BRY",
            playlist.youtubeQueueUrl
        )
    }
}
