package com.onat.plailist.data.local

import kotlinx.coroutines.flow.Flow

interface PlaylistDao {
    fun observePlaylists(): Flow<List<PlaylistWithItems>>
    suspend fun fetchPlaylists(): List<PlaylistWithItems>
    suspend fun savePlaylistWithItems(
        playlist: PlaylistEntity,
        items: List<PlaylistItemEntity>
    )
    suspend fun deleteById(playlistId: String)
}
