package com.onat.plailist.model

import android.net.Uri
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class PlaylistItem(
    val artist: String,
    val song: String,
    val album: String? = null,
    val badge: String? = null,
    val artworkUrl: String? = null
) {
    val id: String
        get() = "${artist.lowercase().trim()} - ${song.lowercase().trim()}"

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PlaylistItem) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}

@Serializable
data class GenerativePlaylistModel(
    val title: String,
    val playlist: List<PlaylistItem>,
    val prompt: String? = null,
    val badges: List<String> = emptyList(),
    val id: String = UUID.randomUUID().toString()
)

@Serializable
data class YouTubeVideo(
    val id: String,
    val title: String,
    val channelTitle: String,
    val thumbnail: String
) {
    val watchUrl: String
        get() = "https://www.youtube.com/watch?v=$id"

    val youtubeMusicUrl: String
        get() = "https://music.youtube.com/watch?v=$id"
}

data class PlaylistSong(
    val item: PlaylistItem,
    val youtubeVideo: YouTubeVideo? = null
) {
    val id: String
        get() = item.id

    val displayTitle: String
        get() = youtubeVideo?.title ?: item.song

    val displayArtist: String
        get() = youtubeVideo?.channelTitle ?: item.artist

    val displayThumbnail: String?
        get() = youtubeVideo?.thumbnail?.takeIf { it.isNotBlank() } ?: item.artworkUrl
}

data class Playlist(
    val title: String,
    val prompt: String,
    val songs: List<PlaylistSong> = emptyList()
) {
    val foundSongs: List<PlaylistSong>
        get() = songs.filter { it.youtubeVideo != null }

    /**
     * Generates an instant playable YouTube playlist queue URL from all matched video IDs
     * without requiring OAuth write scopes (exact port of PlaylistView.youtubeQueueURL).
     */
    val youtubeQueueUrl: String?
        get() {
            val videoIds = foundSongs.mapNotNull { it.youtubeVideo?.id }.filter { it.isNotBlank() }
            if (videoIds.isEmpty()) return null
            return "https://www.youtube.com/watch_videos?video_ids=${videoIds.joinToString(",")}"
        }

    val youtubeMusicQueueUrl: String?
        get() {
            val firstId = foundSongs.firstOrNull()?.youtubeVideo?.id ?: return null
            return "https://music.youtube.com/watch?v=$firstId"
        }

    fun buildYouTubeSearchFallbackUrl(): String {
        val query = Uri.encode("$title playlist")
        return "https://music.youtube.com/search?q=$query"
    }
}

data class AlertMessage(
    val title: String,
    val message: String
)
