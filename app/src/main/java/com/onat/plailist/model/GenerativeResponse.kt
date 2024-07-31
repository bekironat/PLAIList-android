package com.onat.plailist.model

import kotlinx.serialization.Serializable

@Serializable
data class  GenerativeResponse(val title: String,
                               val playlist: List<PlaylistTrack>)