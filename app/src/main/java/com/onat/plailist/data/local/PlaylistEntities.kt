package com.onat.plailist.data.local

import kotlinx.serialization.Serializable

@Serializable
data class PlaylistEntity(
    val playlistId: String,
    val title: String,
    val prompt: String,
    val insertDate: Long = System.currentTimeMillis()
)

@Serializable
data class PlaylistItemEntity(
    val id: Long = 0,
    val ownerId: String,
    val artist: String,
    val song: String,
    val album: String?,
    val badge: String?,
    val artworkUrl: String?,
    val trackOrder: Int
)

@Serializable
data class PlaylistWithItems(
    val playlist: PlaylistEntity,
    val items: List<PlaylistItemEntity>
)
