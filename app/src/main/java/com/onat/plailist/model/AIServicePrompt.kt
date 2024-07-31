package com.onat.plailist.model

import java.util.UUID

data class AIServicePrompt(val id: UUID = UUID.randomUUID(),
                           val title: String,
                           val prompt: String,
                           val playlist: List<PlaylistTrack>)