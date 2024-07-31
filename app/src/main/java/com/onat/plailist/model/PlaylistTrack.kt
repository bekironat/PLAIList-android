package com.onat.plailist.model

import kotlinx.serialization.Serializable

@Serializable
data class PlaylistTrack(val song: String, val artist: String, val album: String)
