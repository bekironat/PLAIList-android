package com.onat.plailist.model

import kotlinx.serialization.Serializable
import java.util.UUID

data class AIServicePrompt(val id: UUID = UUID.randomUUID(),
                           val prompt: String,
                           val playlist: AIPlaylist)

@Serializable
data class AIPlaylist(val title: String, val tracks: List<PlaylistTrack>)

